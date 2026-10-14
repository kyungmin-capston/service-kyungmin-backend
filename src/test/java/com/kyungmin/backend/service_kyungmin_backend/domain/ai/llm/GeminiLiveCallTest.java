package com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

// 실제 Gemini 호출 확인용. LLM_API_KEY 환경변수가 없으면 건너뛰지 않고 실패합니다.
// 무료 한도를 쓰므로 필요할 때만 돌리세요.
class GeminiLiveCallTest {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/openai";
    // gemini-2.5-* 는 신규 사용자에게 404(no longer available)를 반환하므로 후속 모델을 기본값으로 둡니다.
    private static final String MODEL = System.getenv().getOrDefault("LLM_CHAT_MODEL", "gemini-3.5-flash-lite");

    private OpenAiCompatibleLlmClient client(String apiKey) {
        LlmProperties llmProperties = new LlmProperties("gemini", BASE_URL, apiKey, MODEL, MODEL, 20, true);
        return new OpenAiCompatibleLlmClient(llmProperties, RestClient.builder());
    }

    // 환경변수의 실제 키로 Gemini를 호출해 JSON 형태의 답변이 오는지 확인합니다. 키가 없거나 만료됐으면 실패합니다.
    @Test
    void 실제_키로_JSON_응답을_받는다() {
        String apiKey = System.getenv("LLM_API_KEY");
        assertThat(apiKey).as("LLM_API_KEY 환경변수가 설정되지 않았습니다").isNotBlank();

        String result = client(apiKey).complete(MODEL, List.of(
                LlmMessage.system("JSON 한 개만 출력한다. 형식: {\"category\":\"HEALTH\",\"answer\":\"한 문장\"}"),
                LlmMessage.user("강아지 하루 산책 얼마나 해야 돼?")));

        System.out.println("LLM 응답: " + result);
        assertThat(result).contains("{").contains("answer");
    }

    // 일부러 틀린 키로 실제 Gemini를 호출해 인증 실패가 AUTH/CLIENT 예외로 변환되는지 확인합니다.
    @Test
    void 잘못된_키는_AUTH_또는_CLIENT() {
        // Gemini는 잘못된 키에 400(API_KEY_INVALID)을 주는 경우가 있어 둘 다 허용합니다.
        assertThatThrownBy(() -> client("invalid-key").complete(MODEL, List.of(LlmMessage.user("hi"))))
                .isInstanceOf(LlmException.class)
                .extracting(exception -> ((LlmException) exception).getType())
                .isIn(LlmException.Type.AUTH, LlmException.Type.CLIENT);
    }
}
