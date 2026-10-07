package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import java.time.LocalDateTime;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatCategoryEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatRoleEnum;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
// 채팅 메시지 한 건을 API 응답으로 전달하는 DTO입니다.
public class ChatMessageDTO {

	private Integer id; // DB에 저장된 메시지 ID이며, 저장 전에는 null일 수 있습니다.
	private ChatRoleEnum role; // 메시지를 보낸 쪽(USER 또는 ASSISTANT)입니다.
	private String content; // 사용자 입력 또는 AI가 생성한 메시지 본문입니다.
	private ChatCategoryEnum category; // AI 답변의 분류이며, 사용자 메시지에는 보통 null입니다.
	private LocalDateTime createdAt; // 메시지가 저장된 시각이며, 저장 전에는 null일 수 있습니다.

	// 모든 응답 필드를 한 번에 채우는 생성자입니다.
	public ChatMessageDTO(Integer id, ChatRoleEnum role, String content,
			ChatCategoryEnum category, LocalDateTime createdAt) {
		this.id = id; // 전달받은 메시지 ID를 저장합니다.
		this.role = role; // 전달받은 발신 역할을 저장합니다.
		this.content = content; // 전달받은 본문을 저장합니다.
		this.category = category; // 전달받은 답변 분류를 저장합니다.
		this.createdAt = createdAt; // 전달받은 생성 시각을 저장합니다.
	}
}
