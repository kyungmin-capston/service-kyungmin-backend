package com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.extern.slf4j.Slf4j;

// OpenAI 호환 /chat/completions 엔드포인트를 호출합니다. base-url만 바꾸면 Gemini/GPT 모두 사용할 수 있습니다.
@Slf4j
@Component
@ConditionalOnProperty(name = "llm.enabled", havingValue = "true")
public class OpenAiCompatibleLlmClient implements LlmClient {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);

    private final LlmProperties llmProperties;
    private final RestClient restClient;

    public OpenAiCompatibleLlmClient(LlmProperties llmProperties, RestClient.Builder builder) {
        this.llmProperties = llmProperties;

        // 응답이 늦으면 사용자가 오래 기다리므로 읽기 타임아웃을 llm.timeout-seconds로 제한합니다.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT);
        factory.setReadTimeout(Duration.ofSeconds(llmProperties.timeoutSeconds()));

        this.restClient = builder
                .baseUrl(llmProperties.baseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + llmProperties.apiKey())
                .requestFactory(factory)
                .build();
    }

    @Override
    public String complete(String model, List<LlmMessage> messages) {
        if (llmProperties.apiKey() == null || llmProperties.apiKey().isBlank()) {
            throw new LlmException(LlmException.Type.DISABLED, "LLM api key is empty");
        }

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", messages,
                "response_format", Map.of("type", "json_object"));

        JsonNode response;
        try {
            response = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientResponseException exception) {
            // 429는 재시도하면 한도를 더 쓰므로 바로 실패로 넘깁니다.
            LlmException.Type type = toType(exception.getStatusCode());
            log.warn("LLM HTTP {} ({}): {}", exception.getStatusCode().value(), type, exception.getResponseBodyAsString());
            throw new LlmException(type, "LLM HTTP " + exception.getStatusCode().value(), exception);
        } catch (ResourceAccessException exception) {
            throw new LlmException(LlmException.Type.TIMEOUT, "LLM timeout or network error", exception);
        } catch (RestClientException exception) {
            // 본문을 읽는 도중 타임아웃이 나면 ResourceAccessException이 아닌 이 예외로 감싸져 옵니다.
            if (hasIoExceptionCause(exception)) {
                throw new LlmException(LlmException.Type.TIMEOUT, "LLM timeout or network error", exception);
            }
            // 응답 본문을 JSON으로 읽지 못한 경우
            throw new LlmException(LlmException.Type.INVALID_RESPONSE, "LLM response unreadable", exception);
        }

        String content = response == null ? null
                : response.path("choices").path(0).path("message").path("content").asText(null);
        if (content == null || content.isBlank()) {
            throw new LlmException(LlmException.Type.INVALID_RESPONSE, "LLM response has no content");
        }
        return content;
    }

    private static boolean hasIoExceptionCause(Throwable exception) {
        for (Throwable cause = exception.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof IOException) {
                return true;
            }
        }
        return false;
    }

    private static LlmException.Type toType(HttpStatusCode status) {
        int statusCode = status.value();
        // 토큰수 오류
        if (statusCode == 429) {
            return LlmException.Type.RATE_LIMIT;
        }
        // 권한 오류
        if (statusCode == 401 || statusCode == 403) {
            return LlmException.Type.AUTH;
        }
        // 서버 오류
        if (status.is5xxServerError()) {
            return LlmException.Type.SERVER;
        }
        return LlmException.Type.CLIENT;
    }
}
