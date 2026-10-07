package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatCategoryEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatRoleEnum;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
// 채팅 API에서 사용자 메시지와 답변을 묶어 반환하는 DTO입니다.
public class ChatResponseDTO {

	private ChatMessageDTO userMessage; // 이번 요청에서 저장된 사용자 메시지입니다.
	private ChatMessageDTO assistantMessage; // AI 또는 가드레일이 만든 응답 메시지입니다.
	private boolean blocked; // 입력/출력이 정책에 의해 차단되었는지 표시합니다.
	private UsedProfileDTO usedProfile; // 답변에 사용한 펫 프로필 정보의 종류입니다.

	// 네 응답 필드를 직접 지정해야 할 때 사용하는 생성자입니다.
	public ChatResponseDTO(ChatMessageDTO userMessage, ChatMessageDTO assistantMessage,
			boolean blocked, UsedProfileDTO usedProfile) {
		this.userMessage = userMessage; // 사용자 메시지를 응답에 담습니다.
		this.assistantMessage = assistantMessage; // assistant 메시지를 응답에 담습니다.
		this.blocked = blocked; // 차단 여부를 응답에 담습니다.
		this.usedProfile = usedProfile; // 사용된 프로필 표시를 응답에 담습니다.
	}

	// 차단된 경우 고정 안내를 assistant 메시지로 만들어 반환합니다.
	public static ChatResponseDTO blocked(ChatCategoryEnum category, String message) {
		// 이 시점에는 DB ID와 저장 시각이 아직 없으므로 null로 둡니다.
		ChatMessageDTO assistantMessage = new ChatMessageDTO(
				null, ChatRoleEnum.ASSISTANT, message, category, null);
		// 차단 응답에서는 프로필 정보를 사용하지 않은 것으로 표시합니다.
		UsedProfileDTO usedProfile = new UsedProfileDTO(false, false, false);
		// 사용자 메시지는 별도 저장 흐름에서 채우므로 여기서는 비워 둡니다.
		return new ChatResponseDTO(null, assistantMessage, true, usedProfile);
	}

	// 정상 처리된 답변을 assistant 메시지로 만들어 반환합니다.
	public static ChatResponseDTO ok(ChatCategoryEnum category, String answer, UsedProfileDTO usedProfile) {
		// 응답 저장 전이므로 DB ID와 생성 시각은 아직 없습니다.
		ChatMessageDTO assistantMessage = new ChatMessageDTO(
				null, ChatRoleEnum.ASSISTANT, answer, category, null);
		// 정상 응답과 실제 사용한 프로필 정보를 함께 반환합니다.
		return new ChatResponseDTO(null, assistantMessage, false, usedProfile);
	}

	// 응답 생성에 사용된 펫 프로필 항목을 표시하는 내부 DTO입니다.
	@Getter
	@Setter
	@NoArgsConstructor
	public static class UsedProfileDTO {
		private boolean weight; // 몸무게 정보가 답변에 사용되었는지 표시합니다.
		private boolean allergy; // 알러지 정보가 답변에 사용되었는지 표시합니다.
		private boolean age; // 나이 정보가 답변에 사용되었는지 표시합니다.

		// 사용 여부 세 가지를 한 번에 설정하는 생성자입니다.
		public UsedProfileDTO(boolean weight, boolean allergy, boolean age) {
			this.weight = weight; // 몸무게 사용 여부를 저장합니다.
			this.allergy = allergy; // 알러지 사용 여부를 저장합니다.
			this.age = age; // 나이 사용 여부를 저장합니다.
		}
	}
}
