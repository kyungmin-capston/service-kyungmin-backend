package com.kyungmin.backend.service_kyungmin_backend.domain.ai.guardrail;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.PetContext;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatCategoryEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmChatResult;

@Component 
// LLM 답변을 사용자에게 내보내기 전에 안전 규칙을 적용하는 Spring 컴포넌트입니다.
public class OutputGuard {

    // 답변에서 용량처럼 보이는 숫자와 단위를 찾아냅니다.
    private static final Pattern DOSAGE =
        Pattern.compile("\\d+(\\.\\d+)?\\s*(mg|㎎|ml|㎖|정|알|캡슐|cc)", Pattern.CASE_INSENSITIVE);

    // 모델 결과, 원래 질문, 펫 프로필을 받아 검증된 API 응답으로 바꿉니다.
    public ChatResponseDTO apply(LlmChatResult result, String question, PetContext pet) {
        // 건강과 무관한 질문은 더 처리하지 않고 고정 안내로 차단합니다.
        if (result.category() == ChatCategoryEnum.OFF_TOPIC) {
            return ChatResponseDTO.blocked(ChatCategoryEnum.OFF_TOPIC, GuardMessages.OFF_TOPIC);
        }
        // 모델이 만든 답변을 후처리 대상으로 복사합니다.
        String answer = result.answer();

        // 1) 약 용량 숫자는 모델이 지어낼 수 있으므로 제거
        // 숫자+단위가 발견되면 구체 용량 대신 수의사 상담 문구로 치환합니다.
        if (DOSAGE.matcher(answer).find()) {
            answer = DOSAGE.matcher(answer).replaceAll("(용량은 수의사와 상담)");
        }

        // 2) 질문에 등록된 알러지 성분이 나왔는데 답에 알러지 언급이 없으면 경고 추가
        // 펫 알러지 목록 중 사용자의 질문에도 등장한 성분만 골라냅니다.
        List<String> hit = pet.allergies().stream().filter(question::contains).toList();
        // 답변이 해당 알러지를 언급하지 않았다면 안전 경고를 앞에 추가합니다.
        if (!hit.isEmpty() && !answer.contains("알러지") && !answer.contains("알레르기")) {
            answer = "⚠️ " + String.join(", ", hit) + "은(는) 등록된 알러지 항목이에요. 급여하지 마세요.\n\n" + answer;
        }

        // 3) 길이 제한 + 면책 문구
        // 답변을 최대 800글자로 자른 뒤 수의사 면책 안내를 붙입니다.
        answer = truncate(answer, 800) + "\n\n" + GuardMessages.DISCLAIMER;
        // 카테고리와 사용된 프로필 정보까지 응답 DTO로 묶습니다.
        return ChatResponseDTO.ok(result.category(), answer, pet.usage());
    }

    // Unicode 코드 포인트 기준으로 자르면 이모지 같은 문자가 중간에서 깨지지 않습니다.
    private static String truncate(String text, int maxLength) {
        // UTF-16 코드 단위가 아닌 실제 문자 개수를 구합니다.
        int codePointCount = text.codePointCount(0, text.length());
        // 제한보다 짧으면 원문을 그대로 사용합니다.
        if (codePointCount <= maxLength) {
            return text;
        }
        // 제한 길이에 해당하는 UTF-16 위치를 계산해 그 지점까지만 반환합니다.
        return text.substring(0, text.offsetByCodePoints(0, maxLength));
    }
}
