package com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatCategoryEnum;

// LLM이 만든 답변 본문과 자체 분류 결과를 함께 전달하는 값 객체입니다.
public record LlmChatResult(ChatCategoryEnum category, String answer) {
	// category에는 HEALTH/OFF_TOPIC/EMERGENCY 등 분류가, answer에는 모델 답변이 들어갑니다.
}