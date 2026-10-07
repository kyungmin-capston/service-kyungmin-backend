package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatSessionDTO {

	private Integer id;
	private Integer petId;
	private String title;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
