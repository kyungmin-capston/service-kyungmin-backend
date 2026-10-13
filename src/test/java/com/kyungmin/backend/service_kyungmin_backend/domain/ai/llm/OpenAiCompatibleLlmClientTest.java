package com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import com.sun.net.httpserver.HttpServer;

// 로컬 가짜 서버로 상태코드 → LlmException.Type 매핑과 응답 파싱을 확인합니다.
class OpenAiCompatibleLlmClientTest {

    private HttpServer server;
    private final AtomicReference<Integer> status = new AtomicReference<>(200);
    private final AtomicReference<String> responseBody = new AtomicReference<>("");
    private final AtomicReference<Long> delayMillis = new AtomicReference<>(0L);
    private final AtomicReference<String> lastAuthHeader = new AtomicReference<>();
    private final AtomicReference<String> lastRequestBody = new AtomicReference<>();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            lastAuthHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            lastRequestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            try {
                Thread.sleep(delayMillis.get());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
            byte[] responseBytes = responseBody.get().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status.get(), responseBytes.length == 0 ? -1 : responseBytes.length);
            if (responseBytes.length > 0) {
                try (OutputStream outputStream = exchange.getResponseBody()) {
                    outputStream.write(responseBytes);
                }
            }
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private OpenAiCompatibleLlmClient client(String apiKey, int timeoutSeconds) {
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/v1";
        LlmProperties llmProperties = new LlmProperties("test", baseUrl, apiKey, "chat-model", "report-model",
                timeoutSeconds, true);
        return new OpenAiCompatibleLlmClient(llmProperties, RestClient.builder());
    }

    private static final List<LlmMessage> MESSAGES = List.of(LlmMessage.system("sys"), LlmMessage.user("hi"));

    @Test
    void 정상_응답이면_content를_반환하고_키와_모델을_보낸다() {
        responseBody.set("{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"{\\\"category\\\":\\\"HEALTH\\\"}\"}}]}");

        String result = client("test-key", 5).complete("chat-model", MESSAGES);

        assertThat(result).isEqualTo("{\"category\":\"HEALTH\"}");
        assertThat(lastAuthHeader.get()).isEqualTo("Bearer test-key");
        assertThat(lastRequestBody.get())
                .contains("\"model\":\"chat-model\"")
                .contains("\"role\":\"system\"")
                .contains("\"json_object\"");
    }

    @Test
    void 상태_429는_RATE_LIMIT() {
        assertType(429, LlmException.Type.RATE_LIMIT);
    }

    @Test
    void 상태_401은_AUTH() {
        assertType(401, LlmException.Type.AUTH);
    }

    @Test
    void 상태_403은_AUTH() {
        assertType(403, LlmException.Type.AUTH);
    }

    @Test
    void 상태_503은_SERVER() {
        assertType(503, LlmException.Type.SERVER);
    }

    @Test
    void 상태_400은_CLIENT() {
        assertType(400, LlmException.Type.CLIENT);
    }

    @Test
    void 읽기_타임아웃이면_TIMEOUT() {
        delayMillis.set(2_000L);
        responseBody.set("{\"choices\":[]}");

        assertThatThrownBy(() -> client("test-key", 1).complete("chat-model", MESSAGES))
                .isInstanceOf(LlmException.class)
                .extracting(exception -> ((LlmException) exception).getType())
                .isEqualTo(LlmException.Type.TIMEOUT);
    }

    @Test
    void choices가_비어있으면_INVALID_RESPONSE() {
        responseBody.set("{\"choices\":[]}");

        assertThatThrownBy(() -> client("test-key", 5).complete("chat-model", MESSAGES))
                .isInstanceOf(LlmException.class)
                .extracting(exception -> ((LlmException) exception).getType())
                .isEqualTo(LlmException.Type.INVALID_RESPONSE);
    }

    @Test
    void 키가_비어있으면_호출하지_않고_DISABLED() {
        assertThatThrownBy(() -> client("", 5).complete("chat-model", MESSAGES))
                .isInstanceOf(LlmException.class)
                .extracting(exception -> ((LlmException) exception).getType())
                .isEqualTo(LlmException.Type.DISABLED);
        assertThat(lastRequestBody.get()).isNull();
    }

    private void assertType(int httpStatus, LlmException.Type expected) {
        status.set(httpStatus);
        responseBody.set("{\"error\":{\"message\":\"x\"}}");

        assertThatThrownBy(() -> client("test-key", 5).complete("chat-model", MESSAGES))
                .isInstanceOf(LlmException.class)
                .extracting(exception -> ((LlmException) exception).getType())
                .isEqualTo(expected);
    }
}
