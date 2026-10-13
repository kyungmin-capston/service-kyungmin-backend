package com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

// llm.enabled=false(또는 미설정)일 때 쓰는 가짜 구현입니다. 키 없이 개발·테스트할 수 있도록 고정 JSON을 돌려줍니다.
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "llm.enabled", havingValue = "false", matchIfMissing = true)
public class FakeLlmClient implements LlmClient {

    static final String CHAT_RESPONSE =
            "{\"category\":\"HEALTH\",\"answer\":\"(테스트 응답) 증상이 계속되면 동물병원에 방문해 주세요.\"}";
    static final String REPORT_RESPONSE =
            "{\"headline\":\"(테스트) 오늘도 알찬 산책!\",\"summary\":\"(테스트 응답) 꾸준히 산책하고 있어요.\","
                    + "\"tips\":[\"귀가 후 물을 충분히 주세요\"]}";

    private final LlmProperties llmProperties;

    @Override
    public String complete(String model, List<LlmMessage> messages) {
        if (model != null && model.equals(llmProperties.reportModel())) {
            return REPORT_RESPONSE;
        }
        return CHAT_RESPONSE;
    }
}
