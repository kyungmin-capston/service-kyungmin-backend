package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Component;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.PetContext;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;

// 펫 프로필(user_pet)을 LLM 프롬프트용 텍스트와 사용 여부 플래그로 바꿉니다. 챗봇·산책 리포트 공용입니다.
// 값이 없는 항목은 프롬프트에서 줄 자체를 빼서, 모델이 없는 정보를 추측하지 않게 합니다.
@Component
public class PetContextBuilder {

    public PetContext build(UserPet pet) {
        // 펫을 고르지 않은 세션이면 빈 컨텍스트 (프롬프트에는 "등록된 정보 없음" 안내가 들어감)
        if (pet == null) {
            return PetContext.empty();
        }
        List<String> lines = new ArrayList<>();
        boolean hasWeight = pet.getPetWeight() != null && pet.getPetWeight() > 0;
        List<String> allergies = parseAllergies(pet.getPetAllergy());
        String age = pet.getPetBirth() != null ? toAgeText(pet.getPetBirth()) : null;

        lines.add("- 이름: " + pet.getPetName());
        if (hasWeight) lines.add("- 몸무게: " + pet.getPetWeight() + "kg");
        if (!allergies.isEmpty()) lines.add("- 알러지: " + String.join(", ", allergies));
        if (age != null) lines.add("- 나이: " + age);

        return new PetContext("[반려동물 정보]\n" + String.join("\n", lines), hasWeight, allergies, age != null);
    }

    // 프론트가 "닭고기|우유"처럼 | 로 구분해 저장하므로 나눠서 빈 값은 버립니다.
    private List<String> parseAllergies(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split("\\|"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    // 생일을 "N개월" / "N살"로 변환합니다. 미래 날짜처럼 잘못된 값이면 null(프롬프트에서 제외)입니다.
    private String toAgeText(LocalDate birth) {
        Period period = Period.between(birth, DateTimeConverter.today());
        if (period.isNegative()) return null;
        if (period.getYears() < 1) return period.getMonths() + "개월";
        return period.getYears() + "살";
    }
}
