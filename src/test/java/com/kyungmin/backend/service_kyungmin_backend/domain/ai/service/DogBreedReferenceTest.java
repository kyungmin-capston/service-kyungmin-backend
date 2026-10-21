package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.DogBreed;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.DogBreedRepository;

class DogBreedReferenceTest {

    private final DogBreedRepository repository = mock(DogBreedRepository.class);
    private final DatabaseDogBreedReference reference = new DatabaseDogBreedReference(repository);

    DogBreedReferenceTest() {
    when(repository.findAll()).thenReturn(List.of(
        breed("golden-retriever", "골든 리트리버", "golden retriever|골든리트리버", "LARGE", 8, 34,
            "TYPICAL"),
        breed("cavalier", "카발리에 킹 찰스 스패니얼", "cavalier king charles spaniel", "SMALL", 10, 10,
            "TYPICAL"),
        breed("border-collie", "보더 콜리", "border collie", "MEDIUM", 9, 23, "HIGHER")));
    }

    @Test
    void 한글과_영문_견종명으로_노령_및_체중_참고상태를_계산한다() {
        var koreanName = reference.assess("골든리트리버", 40, 9);
        var englishName = reference.assess("Cavalier King Charles Spaniel", 10, 10);

        assertThat(koreanName.seniorStatus()).isEqualTo("SENIOR");
        assertThat(koreanName.weightReferenceStatus()).isEqualTo("ABOVE_REFERENCE_MAX");
        assertThat(koreanName.activityNeed()).isEqualTo("TYPICAL");
        assertThat(englishName.seniorStatus()).isEqualTo("SENIOR");
        assertThat(englishName.weightReferenceStatus()).isEqualTo("NOT_ABOVE_REFERENCE_MAX");
    }

    @Test
    void 활동량이_높은_견종을_참고_분류한다() {
        assertThat(reference.assess("Border Collie", 20, 4).activityNeed()).isEqualTo("HIGHER");
    }

    @Test
    void 미등록_견종은_판정을_만들지_않는다() {
        assertThat(reference.assess("알 수 없는 품종", 40, 9)).isNull();
    }

    private static DogBreed breed(String code, String canonical, String aliases, String size, int seniorAge,
            int maxWeight, String activityNeed) {
        DogBreed breed = new DogBreed();
        breed.setBreedCode(code);
        breed.setCanonicalName(canonical);
        breed.setAliases(aliases);
        breed.setSizeGroup(size);
        breed.setSeniorAgeThresholdYears(seniorAge);
        breed.setReferenceMaxWeightKg(maxWeight);
        breed.setActivityNeed(activityNeed);
        return breed;
    }
}