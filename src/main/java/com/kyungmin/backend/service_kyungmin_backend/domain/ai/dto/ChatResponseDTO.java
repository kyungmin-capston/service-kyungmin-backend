package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponseDTO {

	private ChatMessageDTO userMessage;
	private ChatMessageDTO assistantMessage;
	private boolean blocked;
	private UsedProfileDTO usedProfile;

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class UsedProfileDTO {
		private boolean weight;
		private boolean allergy;
		private boolean age;
	}
}
