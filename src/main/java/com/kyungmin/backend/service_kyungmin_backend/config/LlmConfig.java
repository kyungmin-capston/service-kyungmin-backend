package com.kyungmin.backend.service_kyungmin_backend.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmProperties;

// llm: 설정 바인딩. 구현체는 llm.enabled 값에 따라 OpenAiCompatibleLlmClient / FakeLlmClient 중 하나가 등록된다.
@Configuration
@EnableConfigurationProperties(LlmProperties.class)
public class LlmConfig {
}
