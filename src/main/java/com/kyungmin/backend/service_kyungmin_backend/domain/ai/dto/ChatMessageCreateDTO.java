package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageCreateDTO {

	@NotNull(message = "userId는 필수입니다.")
	private Integer userId;

	@NotBlank(message = "content는 필수입니다.")
	@Size(max = 500, message = "content는 500자를 초과할 수 없습니다.")
	private String content;
}
