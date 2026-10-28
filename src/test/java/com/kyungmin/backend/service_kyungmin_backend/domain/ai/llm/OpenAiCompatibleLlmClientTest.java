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

    // 200 응답이면 choices[0].message.content를 꺼내 반환하고, 요청에 Bearer 키·모델·JSON 응답 형식이 담기는지 확인합니다.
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

    // 요청 한도 초과(429)는 RATE_LIMIT으로 분류되는지 확인합니다.
    @Test
    void 상태_429는_RATE_LIMIT() {
        assertType(429, LlmException.Type.RATE_LIMIT);
    }

    // 인증 실패(401, 잘못되거나 만료된 키)는 AUTH로 분류되는지 확인합니다.
    @Test
    void 상태_401은_AUTH() {
        assertType(401, LlmException.Type.AUTH);
    }

    // 권한 없음(403)도 AUTH로 분류되는지 확인합니다.
    @Test
    void 상태_403은_AUTH() {
        assertType(403, LlmException.Type.AUTH);
    }

    // 제공사 서버 장애(503)는 SERVER로 분류되는지 확인합니다.
    @Test
    void 상태_503은_SERVER() {
        assertType(503, LlmException.Type.SERVER);
    }

    // 잘못된 요청(400)은 CLIENT로 분류되는지 확인합니다.
    @Test
    void 상태_400은_CLIENT() {
        assertType(400, LlmException.Type.CLIENT);
    }

    // 서버가 설정된 타임아웃(1초)보다 늦게(2초) 응답하면 TIMEOUT으로 분류되는지 확인합니다.
    @Test
    void 읽기_타임아웃이면_TIMEOUT() {
        delayMillis.set(2_000L);
        responseBody.set("{\"choices\":[]}");

        assertThatThrownBy(() -> client("test-key", 1).complete("chat-model", MESSAGES))
                .isInstanceOf(LlmException.class)
                .extracting(exception -> ((LlmException) exception).getType())
                .isEqualTo(LlmException.Type.TIMEOUT);
    }

    // 200 응답이어도 choices가 비어 있으면 꺼낼 답변이 없으므로 INVALID_RESPONSE로 분류되는지 확인합니다.
    @Test
    void choices가_비어있으면_INVALID_RESPONSE() {
        responseBody.set("{\"choices\":[]}");

        assertThatThrownBy(() -> client("test-key", 5).complete("chat-model", MESSAGES))
                .isInstanceOf(LlmException.class)
                .extracting(exception -> ((LlmException) exception).getType())
                .isEqualTo(LlmException.Type.INVALID_RESPONSE);
    }

    // API 키가 비어 있으면 서버로 요청을 보내지 않고 바로 DISABLED 예외를 던지는지 확인합니다.
    @Test
    void 키가_비어있으면_호출하지_않고_DISABLED() {
        assertThatThrownBy(() -> client("", 5).complete("chat-model", MESSAGES))
                .isInstanceOf(LlmException.class)
                .extracting(exception -> ((LlmException) exception).getType())
                .isEqualTo(LlmException.Type.DISABLED);
        assertThat(lastRequestBody.get()).isNull();
    }

    // 가짜 서버가 주어진 상태코드로 에러를 응답하게 한 뒤, 클라이언트가 기대한 예외 타입을 던지는지 검사합니다.
    private void assertType(int httpStatus, LlmException.Type expected) {
        status.set(httpStatus);
        responseBody.set("{\"error\":{\"message\":\"x\"}}");

        assertThatThrownBy(() -> client("test-key", 5).complete("chat-model", MESSAGES))
                .isInstanceOf(LlmException.class)
                .extracting(exception -> ((LlmException) exception).getType())
                .isEqualTo(expected);
    }
}
