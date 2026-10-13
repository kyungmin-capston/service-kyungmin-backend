package com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm;

// OpenAI 호환 chat/completions의 messages 배열 한 칸입니다. Jackson이 {role, content}로 직렬화합니다.
public record LlmMessage(String role, String content) {

    public static LlmMessage system(String content) {
        return new LlmMessage("system", content);
    }

    public static LlmMessage user(String content) {
        return new LlmMessage("user", content);
    }

    public static LlmMessage assistant(String content) {
        return new LlmMessage("assistant", content);
    }
}
