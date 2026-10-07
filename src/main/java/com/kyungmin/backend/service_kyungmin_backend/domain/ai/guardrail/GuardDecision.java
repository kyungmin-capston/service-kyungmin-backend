package com.kyungmin.backend.service_kyungmin_backend.domain.ai.guardrail;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatCategoryEnum;

// 입력 가드가 결정한 차단 여부, 분류, 사용자 안내를 한 값으로 전달합니다.
public record GuardDecision(boolean blocked, ChatCategoryEnum category, String message) {

    // 차단 상태와 그 이유/안내를 담은 결과를 만듭니다.
    public static GuardDecision block(ChatCategoryEnum category, String message) {
        return new GuardDecision(true, category, message);
    }

    // 입력을 통과시키며 기본 분류 HEALTH와 빈 안내 문구를 설정합니다.
    public static GuardDecision pass() {
        return new GuardDecision(false, ChatCategoryEnum.HEALTH, "");
    }
}