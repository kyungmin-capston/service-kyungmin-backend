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
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.DailyWalkReportRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.DailyWalkReportResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.WalkAiReport;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmClient;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmMessage;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmProperties;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.WalkAiReportRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper.UserPetWalkMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.service.UserPetWalkService;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkDailySummaryDTO;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
// 산책 기록에서 서버가 계산한 facts를 만들고 AI/RULE 리포트 생성 흐름을 조정합니다.
public class WalkReportService {

	// 어떤 생성 경로를 거치더라도 응답 끝에 동일하게 붙이는 면책 문구입니다.
	private static final String DISCLAIMER = "※ 참고용 정보이며 수의사의 진료를 대신하지 않습니다.";
	// 모델 답변에 포함되면 산책 코멘트 범위를 벗어나거나 의학적 오해를 줄 수 있는 표현입니다.
	private static final List<String> UNSAFE_TERMS = List.of("kcal", "칼로리", "진단", "질병", "병을");
	private static final double REFERENCE_WALK_MINUTES = 50.0;
	private static final double REFERENCE_SPEED_KMH = 5.0;
	private static final double UNKNOWN_BREED_DISTANCE_METERS = 4_000.0;

	private final UserPetWalkRepository walkRepository;
	private final WalkAiReportRepository reportRepository;
	private final WalkReportWriter reportWriter;
	private final DatabaseDogBreedReference dogBreedReference;
	private final LlmClient llmClient;
	private final LlmProperties llmProperties;
	private final ObjectMapper objectMapper;
	private final Resource systemPrompt;
	private final Resource dailySystemPrompt;
	private final UserPetWalkMapper walkMapper;
	private final UserPetWalkService userPetWalkService;

	// 프롬프트를 classpath 리소스로 주입해 배포 환경에 따라 파일 경로를 직접 다루지 않게 합니다.
	public WalkReportService(
			UserPetWalkRepository walkRepository,
			WalkAiReportRepository reportRepository,
			WalkReportWriter reportWriter,
			DatabaseDogBreedReference dogBreedReference,
			LlmClient llmClient,
			LlmProperties llmProperties,
			ObjectMapper objectMapper,
			@Value("classpath:ai/prompts/walk-report-system.txt") Resource systemPrompt,
			@Value("classpath:ai/prompts/daily-walk-report-system.txt") Resource dailySystemPrompt,
			UserPetWalkMapper walkMapper,
			UserPetWalkService userPetWalkService) {
		this.walkRepository = walkRepository;
		this.reportRepository = reportRepository;
		this.reportWriter = reportWriter;
		this.dogBreedReference = dogBreedReference;
		this.llmClient = llmClient;
		this.llmProperties = llmProperties;
		this.objectMapper = objectMapper;
		this.systemPrompt = systemPrompt;
		this.dailySystemPrompt = dailySystemPrompt;
		this.walkMapper = walkMapper;
		this.userPetWalkService = userPetWalkService;
	}

	/** walkId로 산책을 조회하고, 캐시 조회 또는 생성 후 리포트를 반환합니다. */
	public WalkReportResponseDTO getOrCreate(WalkReportRequestDTO request) {
		// 클라이언트는 식별자만 보내고, 원본 산책 수치와 펫 정보는 서버 DB에서 읽습니다.
		UserPetWalk walk = loadWalk(request.getWalkId());
		// 거리·시간·최근 기록 등 모델이 사용할 숫자는 DB 값을 기준으로 서버에서 계산합니다.
		WalkFacts facts = buildFacts(walk);
		Optional<WalkAiReport> stored = reportRepository.findByWalkId(walk.getId());
		// 이미 AI 결과가 있거나 RULE 재시도 간격이 지나지 않았다면 저장된 결과를 재사용합니다.
		if (stored.isPresent() && !shouldRetry(stored.get())) {
			if ("RULE".equals(stored.get().getSource())) {
				// 저장된 템플릿 문구는 최신 facts로 갱신하되, LLM 재시도 시각은 변경하지 않습니다.
				WalkAiReport refreshed = reportWriter.refreshRule(walk.getId(), ruleBasedReport(facts), facts.level());
				return toResponse(refreshed, walk, facts);
			}
			return toResponse(stored.get(), walk, facts);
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
				return toResponse(stored.get(), walk, facts);
			}
			// 첫 생성부터 실패한 경우에는 숫자를 직접 계산한 규칙 기반 문구를 반환합니다.
			content = ruleBasedReport(facts);
			source = "RULE";
		}

		try {
			// 생성이 끝난 뒤에만 짧은 저장 트랜잭션을 열어 AI 호출 중 DB 락을 잡지 않습니다.
			WalkAiReport saved = reportWriter.upsert(walk.getId(), content, facts.level(), source,
					source.equals("AI") ? llmProperties.reportModel() : null);
			return toResponse(saved, walk, facts);
		} catch (DataIntegrityViolationException exception) {
			// 동시 요청의 unique walk_id 충돌이면 먼저 저장된 리포트를 읽어 같은 결과를 돌려줍니다.
			WalkAiReport concurrent = reportRepository.findByWalkId(walk.getId())
					.orElseThrow(() -> exception);
			return toResponse(concurrent, walk, facts);
		}
	}

	/** 이미 저장된 리포트만 읽습니다. 없는 경우 LLM을 호출하지 않고 빈 Optional을 반환합니다. */
	public Optional<WalkReportResponseDTO> findExisting(Integer walkId) {
		Optional<WalkAiReport> report = reportRepository.findByWalkId(walkId);
		if (report.isEmpty()) {
			return Optional.empty();
		}
		UserPetWalk walk = report.get().getWalk();
		return Optional.of(toResponse(report.get(), walk, buildFacts(walk)));
	}

	public List<UserPetWalkDTO> getDailyWalks(Integer petId, LocalDateTime date) {
		return loadDailyWalks(petId, date).stream()
				.map(walkMapper::toResponse)
				.toList();
	}

	/** 하루 산책 목록과 산책별 리포트, 합산된 일일 리포트를 반환합니다. */
	public DailyWalkReportResponseDTO getOrCreateDailyReport(DailyWalkReportRequestDTO request) {
		if (request == null || request.getPetId() == null || request.getDate() == null) {
			throw new IllegalArgumentException("petId and date are required");
		}
		List<UserPetWalk> walks = loadDailyWalks(request.getPetId(), request.getDate());
		if (walks.isEmpty()) {
			throw new IllegalArgumentException("No walks found for pet and date");
		}

		List<UserPetWalkDTO> walkDtos = walks.stream().map(walkMapper::toResponse).toList();
		List<WalkReportResponseDTO> reports = walks.stream()
				.map(walk -> getOrCreate(new WalkReportRequestDTO(walk.getId())))
				.toList();
		UserPet pet = walks.get(0).getPet();
		PetWalkDailySummaryDTO dailyMetrics = userPetWalkService.getDailyWalkSummary(
				request.getPetId(), request.getDate().toLocalDate());
		double totalSeconds = walks.stream()
				.mapToDouble(walk -> {
					Duration duration = Duration.between(walk.getStartAt(), walk.getEndAt());
					return duration.getSeconds() + duration.getNano() / 1_000_000_000.0;
				})
				.sum();
		long totalDistanceMeters = walks.stream().mapToLong(UserPetWalk::getDistance).sum();
		long totalMinutes = Math.max(1, (long) (totalSeconds / 60.0));
		double averageSpeedKmh = totalDistanceMeters / 1000.0 / (totalSeconds / 3600.0);
		String factualSummary = String.format(Locale.ROOT,
				"오늘 총 %s를 %d분 동안 %d회 산책했어요. 평균 속도는 %.1fkm/h예요.",
				formatDistance(totalDistanceMeters), totalMinutes, walks.size(), averageSpeedKmh);

		String headline = pet.getPetName() + "의 하루 산책 리포트";
		String summary = factualSummary;
		List<String> tips;
		String source;
		try {
			Map<String, Object> values = new LinkedHashMap<>();
			values.put("petName", pet.getPetName());
			values.put("walkCount", walks.size());
			values.put("totalDistanceMeters", totalDistanceMeters);
			values.put("totalMinutes", totalMinutes);
			values.put("averageSpeedKmh", roundToOneDecimal(averageSpeedKmh));
			values.put("walks", reports.stream()
					.map(report -> Map.of("headline", report.getHeadline(), "level", report.getLevel()))
					.toList());
			String prompt;
			try (var promptStream = dailySystemPrompt.getInputStream()) {
				prompt = StreamUtils.copyToString(promptStream, StandardCharsets.UTF_8)
						.replace("{{FACTS_JSON}}", objectMapper.writeValueAsString(values));
			}
			AiContent generated = parseReport(llmClient.complete(llmProperties.reportModel(), List.of(
					LlmMessage.system(prompt),
					LlmMessage.user("오늘의 산책 정보를 바탕으로 하루 통합 리포트를 작성해 주세요."))));
			summary = limitLength(factualSummary + " " + generated.summary(), 300);
			tips = generated.tips();
			source = "AI";
		} catch (Exception exception) {
			log.warn("Daily walk report generation failed for pet {} on {}: {}",
					request.getPetId(), request.getDate(), exception.getMessage());
			tips = List.of("산책 후 물을 챙겨 주세요", "오늘 산책한 만큼 편안히 쉴 수 있게 해 주세요");
			summary = limitLength(factualSummary + " 오늘도 산책을 꾸준히 이어가셨어요.", 300);
			source = "RULE";
		}
		return new DailyWalkReportResponseDTO(pet.getId(), pet.getPetName(), request.getDate(),
				walkDtos, reports, walks.size(), totalDistanceMeters, totalMinutes, roundToOneDecimal(averageSpeedKmh),
				dailyMetrics.getIntensityLevel(), dailyMetrics.getEstimatedCaloriesKcal(),
				limitLength(headline, 50), summary, tips, source, DISCLAIMER);
	}

	private List<UserPetWalk> loadDailyWalks(Integer petId, LocalDateTime date) {
		if (petId == null || date == null) {
			throw new IllegalArgumentException("petId and date are required");
		}
		return walkRepository.findByPetIdAndWalkDateOrderByStartAtAsc(petId, date.toLocalDate());
	}

	// walkId에 해당하는 산책과 펫 정보를 조회합니다. 기록이 없으면 생성할 수 없습니다.
	private UserPetWalk loadWalk(Integer walkId) {
		UserPetWalk walk = walkRepository.findReportSourceById(walkId)
				.orElseThrow(() -> new IllegalArgumentException("UserPetWalk not found"));
		return walk;
	}

	// 이번 산책의 측정값과 이전 7일 기록을 바탕으로 AI가 참고할 사실 데이터를 구성합니다.
	private WalkFacts buildFacts(UserPetWalk walk) {
		UserPet pet = walk.getPet();
		Duration duration = Duration.between(walk.getStartAt(), walk.getEndAt());
		if (duration.isZero() || duration.isNegative() || walk.getDistance() < 0) {
			throw new IllegalArgumentException("Walk duration must be positive and distance must not be negative");
		}
		double elapsedSeconds = duration.getSeconds() + duration.getNano() / 1_000_000_000.0;
		double elapsedMinutes = elapsedSeconds / 60.0;
		long minutes = Math.max(1, (long) elapsedMinutes);
		// 분 단위 절삭 없이 실제 경과 초로 평균 속도를 계산합니다.
		double distanceKm = walk.getDistance() / 1000.0;
		double speedKmh = distanceKm / (elapsedSeconds / 3600.0);
		// 현재 산책 시작 시각 직전의 정확히 7일을 대상으로 조회 후보를 가져옵니다.
		LocalDateTime windowStart = walk.getStartAt().minusDays(7);
		List<UserPetWalk> recent = walkRepository.findByPetIdAndWalkDateBetweenOrderByStartAtAsc(
						pet.getId(), windowStart.toLocalDate(), walk.getWalkDate())
				.stream()
				.filter(candidate -> !candidate.getId().equals(walk.getId()))
				.filter(candidate -> !candidate.getStartAt().isBefore(windowStart)
						&& candidate.getStartAt().isBefore(walk.getStartAt()))
				.filter(candidate -> candidate.getDistance() != null && candidate.getDistance() >= 0)
				.toList();

		// 비교 기록이 없거나 평균 거리가 0이면 비교 수치가 없다는 의미로 null을 유지합니다.
		Double averageMeters = recent.isEmpty() ? null
				: recent.stream().mapToInt(UserPetWalk::getDistance).average().orElse(0);
		Double averageKm = averageMeters == null ? null : averageMeters / 1000.0;
		// 평균 대비 변화율은 서버에서 반올림해 계산하므로 모델이 임의로 산출하지 않습니다.
		Integer differencePercent = averageMeters == null || averageMeters == 0 ? null
				: (int) Math.round((walk.getDistance() - averageMeters) / averageMeters * 100);

		Integer ageYears = ageYears(pet.getPetBirth());
		DatabaseDogBreedReference.Assessment breedAssessment = dogBreedReference.assess(pet.getPetBreed(),
				pet.getPetWeight(), ageYears);
		return new WalkFacts(pet.getPetName(), walk.getDistance(), walk.getAverageSpeed(), walk.getStartAt(),
				walk.getEndAt(), walk.getWalkDate(), distanceKm, minutes, speedKmh, recent.size(), averageMeters,
				averageKm, differencePercent, pet.getPetWeight(), pet.getPetBreed(), ageText(pet.getPetBirth()), ageYears,
				breedAssessment,
				level(walk.getDistance(), elapsedMinutes, speedKmh, breedAssessment, ageYears));
	}

	// 시간·거리·속도 중 가장 높은 상대 부담도를 반영하며, AI나 개인 기록 변화율은 등급을 정하지 않습니다.
	private String level(int distanceMeters, double elapsedMinutes, double speedKmh,
			DatabaseDogBreedReference.Assessment breedAssessment, Integer ageYears) {
		double referenceAdjustment = referenceAdjustment(breedAssessment, ageYears);
		double durationRatio = elapsedMinutes / (REFERENCE_WALK_MINUTES * referenceAdjustment);
		double distanceRatio = distanceMeters / (referenceDistanceMeters(breedAssessment) * referenceAdjustment);
		double speedRatio = speedKmh / (REFERENCE_SPEED_KMH * referenceAdjustment);
		double effortRatio = Math.max(durationRatio, Math.max(distanceRatio, speedRatio));

		if (effortRatio < 0.25) {
			return "VERY_LOW";
		}
		if (effortRatio < 0.5) {
			return "LOW";
		}
		if (effortRatio >= 1.75) {
			return "VERY_HIGH";
		}
		if (effortRatio >= 1.0) {
			return "HIGH";
		}
		return "GOOD";
	}

	private double referenceAdjustment(DatabaseDogBreedReference.Assessment breedAssessment, Integer ageYears) {
		double adjustment = 1.0;
		if (breedAssessment != null && "HIGHER".equals(breedAssessment.activityNeed())) {
			adjustment *= 1.25;
		}

		boolean senior = breedAssessment != null
				? "SENIOR".equals(breedAssessment.seniorStatus())
				: ageYears != null && ageYears >= 10;
		if (senior) {
			adjustment *= 0.75;
		}
		return adjustment;
	}

	private double referenceDistanceMeters(DatabaseDogBreedReference.Assessment breedAssessment) {
		if (breedAssessment == null) {
			return UNKNOWN_BREED_DISTANCE_METERS;
		}
		return switch (breedAssessment.sizeGroup()) {
			case "TOY_SMALL" -> 2_000.0;
			case "SMALL" -> 3_000.0;
			case "MEDIUM" -> 4_000.0;
			case "LARGE" -> 6_000.0;
			default -> UNKNOWN_BREED_DISTANCE_METERS;
		};
	}

	// 값이 있는 facts만 JSON으로 prompt에 넣고, 모델 응답은 파싱·검사한 뒤에만 반환합니다.
	private ReportContent generateReport(WalkFacts facts) throws IOException {
		Map<String, Object> values = new LinkedHashMap<>();
		values.put("petName", facts.petName());
		values.put("todayDistanceMeters", facts.distanceMeters());
		values.put("todayDistanceKm", roundToTwoDecimals(facts.distanceKm()));
		values.put("todayMinutes", facts.minutes());
		values.put("todaySpeedKmh", roundToOneDecimal(facts.speedKmh()));
		if (facts.recentWalkCount() > 0) {
			// 과거 기록이 있을 때만 비교 키를 넣어 첫 산책에서 잘못된 비교를 유도하지 않습니다.
			values.put("recent7DaysWalkCount", facts.recentWalkCount());
			if (facts.averageDistanceKm() != null) {
				values.put("recent7DaysAvgDistanceMeters", roundToOneDecimal(facts.averageDistanceMeters()));
				values.put("recent7DaysAvgDistanceKm", roundToTwoDecimals(facts.averageDistanceKm()));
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
		if (facts.breed() != null && !facts.breed().isBlank()) {
			values.put("breed", facts.breed());
		}
		if (facts.breedAssessment() != null) {
			DatabaseDogBreedReference.Assessment assessment = facts.breedAssessment();
			values.put("breedReferenceName", assessment.canonicalBreed());
			values.put("breedSizeGroup", assessment.sizeGroup());
			values.put("seniorAgeThresholdYears", assessment.seniorAgeThresholdYears());
			values.put("seniorReferenceStatus", assessment.seniorStatus());
			values.put("referenceMaxWeightKg", assessment.referenceMaxWeightKg());
			values.put("weightReferenceStatus", assessment.weightReferenceStatus());
			values.put("breedActivityNeed", assessment.activityNeed());
		} else if (facts.breed() != null && !facts.breed().isBlank()) {
			values.put("breedReferenceStatus", "UNSUPPORTED_BREED");
		}
		values.put("level", facts.level());

		String factsJson = objectMapper.writeValueAsString(values);
		String prompt;
		try (var promptStream = systemPrompt.getInputStream()) {
			// JSON 직렬화를 사용해 펫 이름 등 DB 문자열이 prompt 문법을 깨뜨리지 않게 합니다.
			prompt = StreamUtils.copyToString(promptStream, StandardCharsets.UTF_8)
					.replace("{{FACTS_JSON}}", factsJson);
		}
		String raw = llmClient.complete(llmProperties.reportModel(), List.of(
				LlmMessage.system(prompt),
				LlmMessage.user("위 산책 정보를 바탕으로 지정된 JSON 형식의 리포트를 작성해 주세요.")));
		AiContent generated = parseReport(raw);
		String activityRecommendation = activityRecommendation(facts);
		String narrative = activityRecommendation == null ? generated.summary()
				: activityRecommendation + " " + generated.summary();
		return new ReportContent(headline(facts), buildSummary(facts, narrative), generated.tips());
	}

	private String headline(WalkFacts facts) {
		String particle = hasFinalConsonant(facts.petName()) ? "이와" : "와";
		String title = switch (facts.level()) {
			case "VERY_LOW" -> facts.petName() + particle + " 가볍게 산책했어요";
			case "LOW" -> facts.petName() + particle + " 여유롭게 산책했어요";
			case "HIGH" -> facts.petName() + particle + " 활기차게 걸었어요";
			case "VERY_HIGH" -> facts.petName() + particle + " 오래 산책했어요";
			default -> facts.petName() + particle + " 기분 좋게 걸었어요";
		};
		return limitLength(title, 30);
	}

	private boolean hasFinalConsonant(String name) {
		if (name == null || name.isBlank()) {
			return false;
		}
		String trimmedName = name.stripTrailing();
		int codePoint = trimmedName.codePointBefore(trimmedName.length());
		return codePoint >= 0xAC00 && codePoint <= 0xD7A3 && (codePoint - 0xAC00) % 28 != 0;
	}

	private String activityRecommendation(WalkFacts facts) {
		if (facts.breedAssessment() == null || !"HIGHER".equals(facts.breedAssessment().activityNeed())) {
			return null;
		}
		if ("SENIOR".equals(facts.breedAssessment().seniorStatus())) {
			return "활동량이 높은 견종이지만 나이와 컨디션에 맞춰 짧은 산책이나 노즈워크를 해 주세요.";
		}
		if ("HIGH".equals(facts.level()) || "VERY_HIGH".equals(facts.level())) {
			return null;
		}
		return "활동량이 높은 견종이라 컨디션에 맞춰 산책이나 놀이 시간을 더 챙겨 주세요.";
	}

	// 모델 JSON에서 사용하는 요약과 팁만 읽고, 안전 표현과 길이를 검사합니다.
	private AiContent parseReport(String raw) throws IOException {
		// 일부 모델이 JSON 코드 펜스를 덧붙이는 경우에만 바깥 표식을 제거합니다.
		String json = raw == null ? "" : raw.trim()
				.replaceFirst("(?s)^```(?:json)?\\s*", "")
				.replaceFirst("\\s*```$", "");
		JsonNode root = objectMapper.readTree(json);
		String summary = requiredText(root, "summary");
		if (containsUnsafeTerm(summary)) {
			throw new IllegalArgumentException("Unsafe term in summary");
		}
		if (containsNumericCharacter(summary)) {
			throw new IllegalArgumentException("Numeric characters are not allowed in summary");
		}
		List<String> tips = new ArrayList<>();
		JsonNode tipsNode = root.path("tips");
		if (!tipsNode.isArray()) {
			throw new IllegalArgumentException("tips must be an array");
		}
		for (JsonNode tipNode : tipsNode) {
			// 위험 표현이 든 개별 팁은 버리고, 구분자(|)는 저장 형식과 충돌하지 않도록 치환합니다.
			if (tipNode.isTextual() && !containsUnsafeTerm(tipNode.asText())
					&& !containsNumericCharacter(tipNode.asText()) && tips.size() < 3) {
				tips.add(limitLength(tipNode.asText().replace('|', ' '), 50));
			}
		}
		if (tips.isEmpty()) {
			// 사용할 팁이 하나도 없으면 불완전한 AI 응답으로 처리합니다.
			throw new IllegalArgumentException("At least one safe tip is required");
		}
		// 코드 포인트 단위로 제한해 한글이나 이모지가 잘린 surrogate 쌍으로 남지 않게 합니다.
		return new AiContent(limitLength(summary, 300), tips);
	}

	// LLM 장애나 응답 검증 실패 때 동일한 facts만 사용해 항상 완결된 리포트를 만듭니다.
	private ReportContent ruleBasedReport(WalkFacts facts) {
		String headline = headline(facts);
		String summary = buildSummary(facts, "산책을 꾸준히 이어가고 있어요.");
		// LLM이 실패해도 산책 강도에 맞는 여러 행동 팁을 안내합니다.
		List<String> tips = switch (facts.level()) {
			case "VERY_LOW", "LOW" -> List.of(
					"반려견의 속도에 맞춰 여유 있게 산책해 주세요",
					"산책 후 편히 쉴 수 있도록 시간을 챙겨 주세요");
			case "HIGH", "VERY_HIGH" -> List.of(
					"귀가 후 물을 충분히 마실 수 있게 해 주세요",
					"오늘은 무리한 활동보다 충분한 휴식을 권해요",
					"발바닥 패드와 발가락 사이를 확인해 주세요");
			default -> List.of(
					"귀가 후 물을 챙겨 주세요",
					"발바닥과 발가락 사이에 상처나 이물질이 없는지 살펴봐 주세요",
					"산책 후 편하게 쉴 수 있는 시간을 마련해 주세요");
		};
		return new ReportContent(headline, summary, tips);
	}

	// 측정 수치와 평균 비교는 서버가 확정하고, 숫자가 없는 AI 코멘트만 뒤에 덧붙입니다.
	private String buildSummary(WalkFacts facts, String narrative) {
		StringBuilder summary = new StringBuilder();
		summary.append(String.format(Locale.ROOT, "오늘 %s를 %d분 동안 걸었어요. 평균 속도는 %.1fkm/h예요.",
				formatDistance(facts.distanceMeters()), facts.minutes(), facts.speedKmh()));

		if (facts.averageDistanceKm() != null && facts.differencePercent() != null) {
			String averageDistance = formatDistance(facts.averageDistanceMeters());
			if (facts.differencePercent() > 0) {
				summary.append(String.format(Locale.ROOT, " 최근 7일 %d회 산책 평균(%s)보다 %d%% 더 걸었어요.",
						facts.recentWalkCount(), averageDistance, facts.differencePercent()));
			} else if (facts.differencePercent() < 0) {
				summary.append(String.format(Locale.ROOT, " 최근 7일 %d회 산책 평균(%s)보다 %d%% 적게 걸었어요.",
						facts.recentWalkCount(), averageDistance, -facts.differencePercent()));
			} else {
				summary.append(String.format(Locale.ROOT, " 최근 7일 %d회 산책 평균(%s)과 비슷한 거리였어요.",
						facts.recentWalkCount(), averageDistance));
			}
		}

		if (narrative != null && !narrative.isBlank()) {
			summary.append(' ').append(narrative.trim());
		}
		return limitLength(summary.toString(), 300);
	}

	// DB에 파이프로 저장된 팁을 API 배열로 복원하고, 서버 고정 disclaimer를 함께 반환합니다.
	private WalkReportResponseDTO toResponse(WalkAiReport report, UserPetWalk walk, WalkFacts facts) {
		UserPet pet = walk.getPet();
		List<String> tips = report.getTips() == null || report.getTips().isBlank()
				? List.of()
				: List.of(report.getTips().split("\\|", -1)).stream()
						.filter(tip -> !containsNumericCharacter(tip))
						.toList();
		String factualSummary = buildSummary(facts, "");
		String summary = report.getSummary();
		// 구버전 캐시 요약에 현재 facts가 없으면 사실 문장만 반환해 오래된 수치가 노출되지 않게 합니다.
		if (summary == null || !summary.startsWith(factualSummary)) {
			summary = factualSummary;
		} else if ("AI".equals(report.getSource())
				&& containsNumericCharacter(summary.substring(factualSummary.length()))) {
			// 이전 버전에서 저장된 AI 서술의 숫자도 응답에 노출하지 않습니다.
			summary = factualSummary;
		}
		return new WalkReportResponseDTO(walk.getId(), pet.getId(), pet.getPetName(), headline(facts),
				summary, tips, facts.level(), report.getSource(), DISCLAIMER);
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

	private Integer ageYears(LocalDate birthDate) {
		if (birthDate == null || birthDate.isAfter(LocalDate.now())) {
			return null;
		}
		return Period.between(birthDate, LocalDate.now()).getYears();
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

	private boolean containsNumericCharacter(String text) {
		return text.codePoints().anyMatch(Character::isDigit);
	}

	// facts를 소수 첫째 자리까지 반올림해 모델 입력의 불필요한 정밀도를 줄입니다.
	private static double roundToOneDecimal(double value) {
		return Math.round(value * 10.0) / 10.0;
	}

	// 1km 미만의 짧은 거리도 0.0km로 뭉개지지 않도록 미터 단위로 표시합니다.
	private static String formatDistance(double distanceMeters) {
		if (distanceMeters < 1000) {
			return String.format(Locale.ROOT, "%.0fm", distanceMeters);
		}
		return String.format(Locale.ROOT, "%.1fkm", distanceMeters / 1000.0);
	}

	private static double roundToTwoDecimals(double value) {
		return Math.round(value * 100.0) / 100.0;
	}

	// 문자열 길이는 UTF-16 단위가 아닌 Unicode 코드 포인트 수로 제한합니다.
	private static String limitLength(String value, int maxLength) {
		int codePoints = value.codePointCount(0, value.length());
		return codePoints <= maxLength ? value : value.substring(0, value.offsetByCodePoints(0, maxLength));
	}

	// 프롬프트·규칙 생성기가 공유하는 서버 계산값이며, API에 바로 노출하지는 않습니다.
	private record WalkFacts(
			String petName,
			int distanceMeters,
			int averageSpeed,
			LocalDateTime startAt,
			LocalDateTime endAt,
			LocalDate walkDate,
			double distanceKm,
			long minutes,
			double speedKmh,
			int recentWalkCount,
			Double averageDistanceMeters,
			Double averageDistanceKm,
			Integer differencePercent,
			Integer weightKg,
			String breed,
			String age,
			Integer ageYears,
			DatabaseDogBreedReference.Assessment breedAssessment,
			String level) {
	}

	// 저장 전 생성된 리포트 문구입니다. 팁은 DB의 단일 text 컬럼 저장 규약으로 인코딩합니다.
	record ReportContent(String headline, String summary, List<String> tips) {
		String encodedTips() {
			return String.join("|", tips);
		}
	}

	private record AiContent(String summary, List<String> tips) {
	}
}
