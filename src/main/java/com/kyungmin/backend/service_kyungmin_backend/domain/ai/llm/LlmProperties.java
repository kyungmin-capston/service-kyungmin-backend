package com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm;

import org.springframework.boot.context.properties.ConfigurationProperties;

// application.yml의 llm: 블록을 바인딩합니다. 키는 환경변수 LLM_API_KEY로 주입합니다.
@ConfigurationProperties(prefix = "llm")
public record LlmProperties(
        String provider,
        String baseUrl,
        String apiKey,
        String chatModel,
        String reportModel,
        int timeoutSeconds,
        boolean enabled) {
}
