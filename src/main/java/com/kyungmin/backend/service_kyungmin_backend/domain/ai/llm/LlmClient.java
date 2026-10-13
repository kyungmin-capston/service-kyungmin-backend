package com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm;

import java.util.List;

// 챗봇과 산책 리포트가 공용으로 쓰는 LLM 호출 인터페이스입니다.
public interface LlmClient {

    /**
     * @param model    llm.chat-model 또는 llm.report-model
     * @param messages system/user/assistant 순서의 대화
     * @return 모델이 낸 원문 텍스트 (JSON 파싱은 호출부에서)
     * @throws LlmException 호출 실패 시
     */
    String complete(String model, List<LlmMessage> messages);
}
