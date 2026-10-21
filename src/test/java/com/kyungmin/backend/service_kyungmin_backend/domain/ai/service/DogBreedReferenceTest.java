package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DogBreedReferenceTest {

    @Test
    void 한글과_영문_견종명으로_노령_및_체중_참고상태를_계산한다() {
        var koreanName = DogBreedReference.assess("골든리트리버", 40, 9);
        var englishName = DogBreedReference.assess("Cavalier King Charles Spaniel", 10, 10);

        assertThat(koreanName.seniorStatus()).isEqualTo("SENIOR");
        assertThat(koreanName.weightReferenceStatus()).isEqualTo("ABOVE_REFERENCE_MAX");
        assertThat(englishName.seniorStatus()).isEqualTo("SENIOR");
        assertThat(englishName.weightReferenceStatus()).isEqualTo("NOT_ABOVE_REFERENCE_MAX");
    }

    @Test
    void 미등록_견종은_판정을_만들지_않는다() {
        assertThat(DogBreedReference.assess("알 수 없는 품종", 40, 9)).isNull();
    }
}