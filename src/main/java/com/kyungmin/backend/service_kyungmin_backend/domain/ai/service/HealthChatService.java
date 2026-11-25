package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.PetContext;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatMessageCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatCategoryEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.guardrail.GuardDecision;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.guardrail.GuardMessages;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.guardrail.InputGuard;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.guardrail.OutputGuard;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmChatResult;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmClient;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmException;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmMessage;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmProperties;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// 질문 전송 흐름: 조회 → 입력 가드레일 → LLM 호출 → 출력 가드레일 → 저장
// 다른 서비스와 달리 클래스에 @Transactional을 걸지 않습니다. LLM 호출(수 초~수십 초) 동안
// DB 커넥션을 잡고 있지 않도록, 조회·저장은 각 서비스의 짧은 트랜잭션으로 처리합니다.
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthChatService {

    private static final String SYSTEM_PROMPT_PATH = "ai/prompts/chat-system.txt";
    private static final String PET_CONTEXT_PLACEHOLDER = "{{PET_CONTEXT}}";
    private static final String WALK_REPORT_CONTEXT_PLACEHOLDER = "{{WALK_REPORT_CONTEXT}}";
    private static final List<String> WALK_KEYWORDS = List.of("산책", "걷", "걸어", "걸었", "걸음", "보행", "walk");

    private final ChatSessionService chatSessionService;
    private final WalkReportService walkReportService;
    private final InputGuard inputGuard;
    private final OutputGuard outputGuard;
    private final LlmClient llmClient;
    private final LlmProperties llmProperties;
    private final ObjectMapper objectMapper;
    // 기동 시 한 번만 읽어 둡니다. 선언과 동시에 초기화했으므로 Lombok 생성자 파라미터에서는 빠집니다.
    private final String systemPrompt = loadSystemPrompt();

    public ChatResponseDTO sendMessage(Integer sessionId, ChatMessageCreateDTO request) {
        Integer userId = request.getUserId();
        String question = request.getContent();

        // 1) 조회 (읽기 트랜잭션): 세션 소유 확인 + 펫 정보
        PetContext pet = chatSessionService.getPetContext(sessionId, userId);

        // 2) 입력 가드레일: 인젝션·응급 키워드는 LLM을 부르지 않고 고정 문구로 바로 답합니다. (한도 절약)
        GuardDecision guard = inputGuard.check(question);
        if (guard.blocked()) {
            return chatSessionService.saveTurn(sessionId, userId, question,
                    ChatResponseDTO.blocked(guard.category(), guard.message()));
        }

        // 3) 대화 기록과 산책 질문의 최신 리포트를 조회합니다.
        List<LlmMessage> history = chatSessionService.getHistory(sessionId, userId);
        boolean walkRelated = isWalkRelated(question);
        WalkReportPromptContext walkReport = walkRelated
                ? getWalkReportContext(sessionId, userId)
                : unavailableWalkReport();
        String walkReportContext = serializeWalkReportContext(walkReport);

        // 4) LLM 호출 (트랜잭션 밖) + 출력 가드레일
        ChatResponseDTO draft;
        try {
            String raw = llmClient.complete(
                    llmProperties.chatModel(), buildMessages(pet, walkReportContext, history, question));
            draft = outputGuard.apply(parse(raw, walkRelated, walkReport), question, pet);
        } catch (LlmException exception) {
            // 한도 초과(429)·키 오류·타임아웃·잘못된 응답 모두 ERROR로 안내합니다.
            log.warn("chat llm failed ({}): {}", exception.getType(), exception.getMessage());
            draft = ChatResponseDTO.ok(ChatCategoryEnum.ERROR, GuardMessages.ERROR,
                    new ChatResponseDTO.UsedProfileDTO(false, false, false));
        }

        // 5) 저장 (쓰기 트랜잭션): 질문·답변 2행 + 세션 제목·마지막 대화 시각: ERROR도 저장해 두면 장애 시점을 나중에 확인할 수 있습니다.
        return chatSessionService.saveTurn(sessionId, userId, question, draft);
    }

    // system(규칙 + 펫 정보) → 최근 대화 기록 → 이번 질문 순서로 메시지를 구성합니다.
    private List<LlmMessage> buildMessages(
            PetContext pet, String walkReportContext, List<LlmMessage> history, String question) {
        List<LlmMessage> messages = new ArrayList<>();
        String prompt = systemPrompt
                .replace(PET_CONTEXT_PLACEHOLDER, pet.textOrEmptyNotice())
                .replace(WALK_REPORT_CONTEXT_PLACEHOLDER, walkReportContext);
        messages.add(LlmMessage.system(prompt));
        messages.addAll(history);
        messages.add(LlmMessage.user(question));
        return messages;
    }

    private WalkReportPromptContext getWalkReportContext(Integer sessionId, Integer userId) {
        Integer petId = chatSessionService.getSessionPetId(sessionId, userId);
        if (petId == null) {
            return unavailableWalkReport();
        }

        Optional<WalkReportResponseDTO> report = walkReportService.findLatestExistingForPet(petId);
        if (report.isEmpty()) {
            return unavailableWalkReport();
        }

        WalkReportResponseDTO value = report.get();
        return new WalkReportPromptContext(
                true, value.getHeadline(), value.getSummary(), value.getTips(), value.getLevel());
    }

    private static WalkReportPromptContext unavailableWalkReport() {
        return new WalkReportPromptContext(false, null, null, List.of(), null);
    }

    private String serializeWalkReportContext(WalkReportPromptContext context) {
        try {
            return objectMapper.writeValueAsString(context);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize walk report context", exception);
        }
    }

    private static boolean isWalkRelated(String question) {
        String normalized = question.toLowerCase(Locale.ROOT);
        return WALK_KEYWORDS.stream().anyMatch(normalized::contains);
    }

    // LLM 원문을 {category, answer}로 해석합니다.
    // TODO: B 담당 공용 JSON 파서가 나오면 그걸로 교체
    private LlmChatResult parse(String raw, boolean walkRelated, WalkReportPromptContext walkReport) {
        // 모델이 ```json ... ``` 코드펜스로 감싸는 경우가 있어 첫 { ~ 마지막 }만 잘라냅니다.
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new LlmException(LlmException.Type.INVALID_RESPONSE, "LLM response is not JSON");
        }

        JsonNode node;
        try {
            node = objectMapper.readTree(raw.substring(start, end + 1));
        } catch (JsonProcessingException exception) {
            throw new LlmException(LlmException.Type.INVALID_RESPONSE, "LLM response is not JSON", exception);
        }

        ChatCategoryEnum category = toCategory(node.path("category").asText(""));
        boolean forceWalkHealth = walkRelated && category == ChatCategoryEnum.OFF_TOPIC;
        if (forceWalkHealth) {
            category = ChatCategoryEnum.HEALTH;
        }
        String answer = node.path("answer").asText("").strip();
        if (forceWalkHealth && answer.isEmpty()) {
            answer = walkReportAnswer(walkReport);
        }
        // OFF_TOPIC은 OutputGuard가 고정 문구로 바꾸므로 answer가 비어도 됩니다. 그 외에는 본문이 있어야 합니다.
        if (category != ChatCategoryEnum.OFF_TOPIC && answer.isEmpty()) {
            throw new LlmException(LlmException.Type.INVALID_RESPONSE, "LLM answer is empty");
        }
        return new LlmChatResult(category, answer);
    }

    private static String walkReportAnswer(WalkReportPromptContext report) {
        if (report.available() && report.summary() != null && !report.summary().isBlank()) {
            return report.summary();
        }
        return "산책은 반려견의 나이와 컨디션에 맞춰 무리하지 않는 범위에서 진행해 주세요.";
    }

    // 모델이 낼 수 있는 값은 HEALTH/EMERGENCY/OFF_TOPIC뿐입니다.
    // 소문자는 맞춰 주고, 오타나 그 밖의 값은 HEALTH로 믿지 않고 안전하게 OFF_TOPIC으로 처리합니다.
    private static ChatCategoryEnum toCategory(String value) {
        return switch (value.strip().toUpperCase(Locale.ROOT)) {
            case "HEALTH" -> ChatCategoryEnum.HEALTH;
            case "EMERGENCY" -> ChatCategoryEnum.EMERGENCY;
            default -> ChatCategoryEnum.OFF_TOPIC;
        };
    }

    private record WalkReportPromptContext(
            boolean available, String headline, String summary, List<String> tips, String level) {
    }

    private static String loadSystemPrompt() {
        try {
            String prompt = StreamUtils.copyToString(
                    new ClassPathResource(SYSTEM_PROMPT_PATH).getInputStream(), StandardCharsets.UTF_8);
            if (prompt.isBlank()) {
                throw new IllegalStateException(SYSTEM_PROMPT_PATH + " is empty");
            }
            return prompt;
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to read " + SYSTEM_PROMPT_PATH, exception);
        }
    }
}
