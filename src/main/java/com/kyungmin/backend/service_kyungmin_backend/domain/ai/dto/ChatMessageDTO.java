package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import java.time.LocalDateTime;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatCategoryEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatRoleEnum;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDTO {

	private Integer id;
	private ChatRoleEnum role;
	private String content;
	private ChatCategoryEnum category;
	private LocalDateTime createdAt;
}
