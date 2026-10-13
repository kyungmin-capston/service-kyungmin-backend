package com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm;

import lombok.Getter;

// LLM 호출 실패를 하나의 예외로 모읍니다. 호출부는 이 예외를 잡아 ERROR 응답이나 RULE 리포트로 폴백합니다.
@Getter
public class LlmException extends RuntimeException {

    public enum Type {
        DISABLED,         // 키 없음
        RATE_LIMIT,       // 429 무료 한도 초과
        AUTH,             // 401/403 키 오류
        SERVER,           // 5xx
        CLIENT,           // 그 밖의 4xx (잘못된 모델명 등)
        TIMEOUT,          // 연결/읽기 타임아웃, 네트워크 오류
        INVALID_RESPONSE  // 응답에 답변 본문이 없거나 읽을 수 없음
    }

    private final Type type;

    public LlmException(Type type, String message) {
        super(message);
        this.type = type;
    }

    public LlmException(Type type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;
    }
}
