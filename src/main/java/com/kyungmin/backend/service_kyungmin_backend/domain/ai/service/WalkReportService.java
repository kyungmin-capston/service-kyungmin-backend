package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.WalkAiReport;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmClient;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmMessage;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmProperties;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.WalkAiReportRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
// 산책 기록에서 서버가 계산한 facts를 만들고 AI/RULE 리포트 생성 흐름을 조정합니다.
public class WalkReportService {

	// 어떤 생성 경로를 거치더라도 응답 끝에 동일하게 붙이는 면책 문구입니다.
	private static final String DISCLAIMER = "※ 참고용 정보이며 수의사의 진료를 대신하지 않습니다.";
	// 모델 답변에 포함되면 산책 코멘트 범위를 벗어나거나 의학적 오해를 줄 수 있는 표현입니다.
	private static final List<String> UNSAFE_TERMS = List.of("kcal", "칼로리", "진단", "질병", "병을");

	private final UserPetWalkRepository walkRepository;
	private final WalkAiReportRepository reportRepository;
	private final WalkReportWriter reportWriter;
	private final LlmClient llmClient;
	private final LlmProperties llmProperties;
	private final ObjectMapper objectMapper;
	private final Resource systemPrompt;

	// 프롬프트를 classpath 리소스로 주입해 배포 환경에 따라 파일 경로를 직접 다루지 않게 합니다.
	public WalkReportService(
			UserPetWalkRepository walkRepository,
			WalkAiReportRepository reportRepository,
			WalkReportWriter reportWriter,
			LlmClient llmClient,
			LlmProperties llmProperties,
			ObjectMapper objectMapper,
			@Value("classpath:ai/prompts/walk-report-system.txt") Resource systemPrompt) {
		this.walkRepository = walkRepository;
		this.reportRepository = reportRepository;
		this.reportWriter = reportWriter;
		this.llmClient = llmClient;
		this.llmProperties = llmProperties;
		this.objectMapper = objectMapper;
		this.systemPrompt = systemPrompt;
	}

	/** 산책 소유권을 확인하고, 캐시 조회 또는 생성 후 리포트를 반환합니다. */
	public WalkReportResponseDTO getOrCreate(WalkReportRequestDTO request) {
		// 먼저 소유자를 확인해 다른 사용자의 산책 데이터가 LLM이나 응답으로 전달되지 않게 합니다.
		UserPetWalk walk = loadOwnedWalk(request.getWalkId(), request.getUserId());
		// 거리·시간·최근 기록 등 모델이 사용할 숫자는 DB 값을 기준으로 서버에서 계산합니다.
		WalkFacts facts = buildFacts(walk);
		Optional<WalkAiReport> stored = reportRepository.findByWalkId(walk.getId());
		// 이미 AI 결과가 있거나 RULE 재시도 간격이 지나지 않았다면 저장된 결과를 재사용합니다.
		if (stored.isPresent() && !shouldRetry(stored.get())) {
			return toResponse(stored.get(), walk);
		}

		ReportContent content;
		String source;
		try {
			// LLM 호출과 JSON 검증은 별도 writer 트랜잭션 밖에서 실행합니다.
			content = generateReport(facts);
			source = "AI";
		} catch (Exception exception) {
			// 네트워크, 응답 형식, 안전 검사 중 하나라도 실패하면 자동 리포트 생성을 중단합니다.
			log.warn("Walk report generation failed for walk {}: {}", walk.getId(), exception.getMessage());
			if (stored.isPresent()) {
				// 기존 RULE이 있으면 템플릿 결과는 유지하고 다음 AI 재시도를 24시간 뒤로 미룹니다.
				reportWriter.markRetryAttempt(walk.getId());
				return toResponse(stored.get(), walk);
			}
			// 첫 생성부터 실패한 경우에는 숫자를 직접 계산한 규칙 기반 문구를 반환합니다.
			content = ruleBasedReport(facts);
			source = "RULE";
		}

		try {
			// 생성이 끝난 뒤에만 짧은 저장 트랜잭션을 열어 AI 호출 중 DB 락을 잡지 않습니다.
			WalkAiReport saved = reportWriter.upsert(walk.getId(), content, facts.level(), source,
					source.equals("AI") ? llmProperties.reportModel() : null);
			return toResponse(saved, walk);
		} catch (DataIntegrityViolationException exception) {
			// 동시 요청의 unique walk_id 충돌이면 먼저 저장된 리포트를 읽어 같은 결과를 돌려줍니다.
			WalkAiReport concurrent = reportRepository.findByWalkId(walk.getId())
					.orElseThrow(() -> exception);
			return toResponse(concurrent, walk);
		}
	}

	/** 이미 저장된 리포트만 읽습니다. 없는 경우 LLM을 호출하지 않고 빈 Optional을 반환합니다. */
	public Optional<WalkReportResponseDTO> findExisting(Integer walkId, Integer userId) {
		Optional<WalkAiReport> report = reportRepository.findByWalkId(walkId);
		if (report.isEmpty()) {
			return Optional.empty();
		}
		UserPetWalk walk = report.get().getWalk();
		if (!walk.getPet().getUser().getId().equals(userId)) {
			throw new IllegalArgumentException("Not your walk");
		}
		return Optional.of(toResponse(report.get(), walk));
	}

	// 산책·펫·사용자 관계를 한 번에 읽고, 리포트 생성 전에 요청 사용자가 실제 소유자인지 확인합니다.
	private UserPetWalk loadOwnedWalk(Integer walkId, Integer userId) {
		UserPetWalk walk = walkRepository.findReportSourceById(walkId)
				.orElseThrow(() -> new IllegalArgumentException("UserPetWalk not found"));
		if (!walk.getPet().getUser().getId().equals(userId)) {
			throw new IllegalArgumentException("Not your walk");
		}
		return walk;
	}

	// 이번 산책의 측정값과 이전 7일 기록을 바탕으로 AI가 참고할 사실 데이터를 구성합니다.
	private WalkFacts buildFacts(UserPetWalk walk) {
		UserPet pet = walk.getPet();
		// 저장된 시각 차이를 분으로 구하고, 0분 나눗셈을 막기 위해 최소 1분으로 보정합니다.
		long minutes = Math.max(1, Duration.between(walk.getStartAt(), walk.getEndAt()).toMinutes());
		// DB 거리는 미터 단위이므로 킬로미터로 변환하며, 평균 속도는 km/h로 환산합니다.
		double distanceKm = walk.getDistance() / 1000.0;
		double speedKmh = distanceKm / (minutes / 60.0);
		// 날짜 범위 조회 결과에서 현재 산책은 빼 과거 기록만 평균 비교에 사용합니다.
		List<UserPetWalk> recent = walkRepository.findByPetIdAndWalkDateBetweenOrderByStartAtAsc(
						pet.getId(), walk.getWalkDate().minusDays(7), walk.getWalkDate())
				.stream()
				.filter(candidate -> !candidate.getId().equals(walk.getId()))
				.toList();

		// 비교 기록이 없거나 평균 거리가 0이면 비교 수치가 없다는 의미로 null을 유지합니다.
		Double averageKm = recent.isEmpty() ? null
				: recent.stream().mapToInt(UserPetWalk::getDistance).average().orElse(0) / 1000.0;
		// 평균 대비 변화율은 서버에서 반올림해 계산하므로 모델이 임의로 산출하지 않습니다.
		Integer differencePercent = averageKm == null || averageKm == 0 ? null
				: (int) Math.round((distanceKm - averageKm) / averageKm * 100);

		return new WalkFacts(pet.getPetName(), distanceKm, minutes, speedKmh, recent.size(), averageKm,
			differencePercent, pet.getPetWeight(), ageText(pet.getPetBirth()), level(minutes, differencePercent));
	}

	// 카드 색상과 문구 톤에 사용할 level은 AI 응답이 아니라 고정 기준으로 판정합니다.
	private String level(long minutes, Integer differencePercent) {
		if (minutes < 10 || (differencePercent != null && differencePercent <= -40)) {
			return "LOW";
		}
		if (minutes > 90 || (differencePercent != null && differencePercent >= 80)) {
			return "HIGH";
		}
		return "GOOD";
	}

	// 값이 있는 facts만 JSON으로 prompt에 넣고, 모델 응답은 파싱·검사한 뒤에만 반환합니다.
	private ReportContent generateReport(WalkFacts facts) throws IOException {
		Map<String, Object> values = new LinkedHashMap<>();
		values.put("petName", facts.petName());
		values.put("todayDistanceKm", roundToOneDecimal(facts.distanceKm()));
		values.put("todayMinutes", facts.minutes());
		values.put("todaySpeedKmh", roundToOneDecimal(facts.speedKmh()));
		if (facts.recentWalkCount() > 0) {
			// 과거 기록이 있을 때만 비교 키를 넣어 첫 산책에서 잘못된 비교를 유도하지 않습니다.
			values.put("recent7DaysWalkCount", facts.recentWalkCount());
			if (facts.averageDistanceKm() != null) {
				values.put("recent7DaysAvgDistanceKm", roundToOneDecimal(facts.averageDistanceKm()));
			}
			if (facts.differencePercent() != null) {
				values.put("diffPercentVsAvg", facts.differencePercent());
			}
		}
		if (facts.weightKg() != null) {
			values.put("weightKg", facts.weightKg());
		}
		if (facts.age() != null) {
			values.put("age", facts.age());
		}
		values.put("level", facts.level());

		String factsJson = objectMapper.writeValueAsString(values);
		String prompt;
		try (var promptStream = systemPrompt.getInputStream()) {
			// JSON 직렬화를 사용해 펫 이름 등 DB 문자열이 prompt 문법을 깨뜨리지 않게 합니다.
			prompt = StreamUtils.copyToString(promptStream, StandardCharsets.UTF_8)
					.replace("{{FACTS_JSON}}", factsJson);
		}
		String raw = llmClient.complete(llmProperties.reportModel(), List.of(LlmMessage.system(prompt)));
		return parseReport(raw);
	}

	// 모델 JSON을 읽고 필수 필드, 위험 표현, 팁 개수와 글자 수를 검사합니다.
	private ReportContent parseReport(String raw) throws IOException {
		// 일부 모델이 JSON 코드 펜스를 덧붙이는 경우에만 바깥 표식을 제거합니다.
		String json = raw == null ? "" : raw.trim()
				.replaceFirst("(?s)^```(?:json)?\\s*", "")
				.replaceFirst("\\s*```$", "");
		JsonNode root = objectMapper.readTree(json);
		String headline = requiredText(root, "headline");
		String summary = requiredText(root, "summary");
		if (containsUnsafeTerm(headline) || containsUnsafeTerm(summary)) {
			// 제목이나 요약의 검증 실패는 부분 사용하지 않고 상위에서 RULE 생성으로 전환합니다.
			throw new IllegalArgumentException("Unsafe content in walk report");
		}

		List<String> tips = new ArrayList<>();
		JsonNode tipsNode = root.path("tips");
		if (!tipsNode.isArray()) {
			throw new IllegalArgumentException("tips must be an array");
		}
		for (JsonNode tipNode : tipsNode) {
			// 위험 표현이 든 개별 팁은 버리고, 구분자(|)는 저장 형식과 충돌하지 않도록 치환합니다.
			if (tipNode.isTextual() && !containsUnsafeTerm(tipNode.asText()) && tips.size() < 3) {
				tips.add(limitLength(tipNode.asText().replace('|', ' '), 50));
			}
		}
		if (tips.isEmpty()) {
			// 사용할 팁이 하나도 없으면 불완전한 AI 응답으로 처리합니다.
			throw new IllegalArgumentException("At least one safe tip is required");
		}
		// 코드 포인트 단위로 제한해 한글이나 이모지가 잘린 surrogate 쌍으로 남지 않게 합니다.
		return new ReportContent(limitLength(headline, 30), limitLength(summary, 300), tips);
	}

	// LLM 장애나 응답 검증 실패 때 동일한 facts만 사용해 항상 완결된 리포트를 만듭니다.
	private ReportContent ruleBasedReport(WalkFacts facts) {
		String headline = switch (facts.level()) {
			case "LOW" -> "가볍게 다녀온 산책이에요";
			case "HIGH" -> "오늘은 많이 걸었어요!";
			default -> "알맞은 산책이었어요";
		};
		String summary = String.format("오늘 %.1fkm를 %d분 동안 걸었어요.", facts.distanceKm(), facts.minutes());
		if (facts.differencePercent() != null) {
			summary += facts.differencePercent() >= 0
					? String.format(" 최근 7일 평균보다 %d%% 더 걸었어요.", facts.differencePercent())
					: String.format(" 최근 7일 평균보다 %d%% 적게 걸었어요.", -facts.differencePercent());
		}
		List<String> tips = facts.level().equals("HIGH")
				? List.of("물을 충분히 주고 푹 쉬게 해 주세요", "발바닥 패드를 확인해 주세요")
				: List.of("귀가 후 물을 챙겨 주세요");
		return new ReportContent(headline, summary, tips);
	}

	// DB에 파이프로 저장된 팁을 API 배열로 복원하고, 서버 고정 disclaimer를 함께 반환합니다.
	private WalkReportResponseDTO toResponse(WalkAiReport report, UserPetWalk walk) {
		UserPet pet = walk.getPet();
		List<String> tips = report.getTips() == null || report.getTips().isBlank()
				? List.of()
				: List.of(report.getTips().split("\\|", -1));
		return new WalkReportResponseDTO(walk.getId(), pet.getId(), pet.getPetName(), report.getHeadline(),
				report.getSummary(), tips, report.getLevel(), report.getSource(), DISCLAIMER);
	}

	// AI 리포트는 재호출하지 않고, RULE 리포트만 마지막 생성/재시도 시각으로부터 24시간 후 재시도합니다.
	private boolean shouldRetry(WalkAiReport report) {
		return "RULE".equals(report.getSource())
				&& (report.getCreatedAt() == null || !report.getCreatedAt().isAfter(LocalDateTime.now().minusHours(24)));
	}

	// 출생 정보가 유효할 때만 연·월 나이를 만들어 모델에 전달합니다.
	private String ageText(LocalDate birthDate) {
		if (birthDate == null || birthDate.isAfter(LocalDate.now())) {
			return null;
		}
		Period age = Period.between(birthDate, LocalDate.now());
		if (age.getYears() == 0) {
			return age.getMonths() + "개월";
		}
		return age.getYears() + "년 " + age.getMonths() + "개월";
	}

	// 필수 응답 필드가 문자열이 아니거나 비어 있으면 모델 응답을 거부합니다.
	private String requiredText(JsonNode root, String field) {
		JsonNode value = root.path(field);
		if (!value.isTextual() || value.asText().isBlank()) {
			throw new IllegalArgumentException("Missing " + field);
		}
		return value.asText();
	}

	// 금칙 표현 비교는 실행 환경의 기본 언어 설정에 좌우되지 않도록 고정 locale로 소문자화합니다.
	private boolean containsUnsafeTerm(String text) {
		String normalized = text.toLowerCase(Locale.ROOT);
		return UNSAFE_TERMS.stream().anyMatch(normalized::contains);
	}

	// facts를 소수 첫째 자리까지 반올림해 모델 입력의 불필요한 정밀도를 줄입니다.
	private static double roundToOneDecimal(double value) {
		return Math.round(value * 10.0) / 10.0;
	}

	// 문자열 길이는 UTF-16 단위가 아닌 Unicode 코드 포인트 수로 제한합니다.
	private static String limitLength(String value, int maxLength) {
		int codePoints = value.codePointCount(0, value.length());
		return codePoints <= maxLength ? value : value.substring(0, value.offsetByCodePoints(0, maxLength));
	}

	// 프롬프트·규칙 생성기가 공유하는 서버 계산값이며, API에 바로 노출하지는 않습니다.
	private record WalkFacts(
			String petName,
			double distanceKm,
			long minutes,
			double speedKmh,
			int recentWalkCount,
			Double averageDistanceKm,
			Integer differencePercent,
			Integer weightKg,
			String age,
			String level) {
	}

	// 저장 전 생성된 리포트 문구입니다. 팁은 DB의 단일 text 컬럼 저장 규약으로 인코딩합니다.
	record ReportContent(String headline, String summary, List<String> tips) {
		String encodedTips() {
			return String.join("|", tips);
		}
	}
}
