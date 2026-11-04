package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import java.util.Arrays;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.DogBreed;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.DogBreedRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DatabaseDogBreedReference {

    private final DogBreedRepository dogBreedRepository;

    public Assessment assess(String breedName, Integer weightKg, Integer ageYears) {
        if (breedName == null || breedName.isBlank()) {
            return null;
        }

        String normalizedBreedName = normalize(breedName);
        DogBreed breed = dogBreedRepository.findAll().stream()
                .filter(candidate -> matches(candidate, normalizedBreedName))
                .findFirst()
                .orElse(null);
        if (breed == null) {
            return null;
        }

        String seniorStatus = ageYears == null ? "AGE_UNKNOWN"
                : ageYears >= breed.getSeniorAgeThresholdYears() ? "SENIOR" : "NOT_SENIOR";
        String weightStatus = weightKg == null || weightKg <= 0 ? "WEIGHT_UNKNOWN"
                : weightKg > breed.getReferenceMaxWeightKg() ? "ABOVE_REFERENCE_MAX" : "NOT_ABOVE_REFERENCE_MAX";
        return new Assessment(breed.getCanonicalName(), breed.getSizeGroup(), breed.getSeniorAgeThresholdYears(),
                seniorStatus, breed.getReferenceMaxWeightKg(), weightStatus, breed.getActivityNeed());
    }

    private boolean matches(DogBreed breed, String normalizedBreedName) {
        return normalize(breed.getCanonicalName()).equals(normalizedBreedName)
                || Arrays.stream(breed.getAliases().split("\\|"))
                        .map(DatabaseDogBreedReference::normalize)
                        .anyMatch(normalizedBreedName::equals);
    }

    private static String normalize(String breedName) {
        return breedName.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
    }

    public record Assessment(String canonicalBreed, String sizeGroup, int seniorAgeThresholdYears, String seniorStatus,
            int referenceMaxWeightKg, String weightReferenceStatus, String activityNeed) {
    }
}