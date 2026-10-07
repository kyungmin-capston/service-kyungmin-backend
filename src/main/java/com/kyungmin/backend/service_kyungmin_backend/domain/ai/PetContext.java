package com.kyungmin.backend.service_kyungmin_backend.domain.ai;

import java.util.List;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatResponseDTO;

// 펫 프로필을 프롬프트와 응답의 사용 여부 표시 양쪽에서 재사용하는 값 객체입니다.
public record PetContext(String text, boolean hasWeight, List<String> allergies, boolean hasAge) {

    // 프로필이 없을 때 모델에게 일반 기준으로 답하도록 전달할 안내 문구입니다.
    private static final String EMPTY_NOTICE =
            "[반려동물 정보] 등록된 정보 없음. 일반적인 기준으로 답하고, 몸무게·알러지에 따라 달라지는 내용이면 프로필 등록을 한 문장으로 권해라.";

    // null 입력을 안전한 기본값으로 바꾸고 알러지 목록을 외부에서 수정할 수 없게 복사합니다.
    public PetContext {
        text = text == null ? "" : text; // 프롬프트 텍스트가 없으면 빈 문자열로 보관합니다.
        allergies = allergies == null ? List.of() : List.copyOf(allergies); // null 목록은 빈 목록으로 바꿉니다.
    }

    // 펫 정보가 전혀 없을 때 사용할 빈 컨텍스트를 만듭니다.
    public static PetContext empty() {
        return new PetContext("", false, List.of(), false);
    }

    // 프롬프트에 넣을 텍스트가 비었으면 모델용 기본 안내를 대신 반환합니다.
    public String textOrEmptyNotice() {
        return text.isBlank() ? EMPTY_NOTICE : text;
    }

    // API 응답에 표시할 몸무게/알러지/나이 사용 여부를 DTO로 변환합니다.
    public ChatResponseDTO.UsedProfileDTO usage() {
        return new ChatResponseDTO.UsedProfileDTO(hasWeight, !allergies.isEmpty(), hasAge);
    }
}