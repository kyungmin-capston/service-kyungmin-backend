package com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "dog_breed")
public class DogBreed {

    @Id
    @Column(name = "breed_code", length = 60)
    private String breedCode;

    @Column(name = "canonical_name", length = 80, nullable = false)
    private String canonicalName;

    @Column(name = "aliases", columnDefinition = "text", nullable = false)
    private String aliases;

    @Column(name = "size_group", length = 20, nullable = false)
    private String sizeGroup;

    @Column(name = "senior_age_threshold_years", nullable = false)
    private Integer seniorAgeThresholdYears;

    @Column(name = "reference_max_weight_kg", nullable = false)
    private Integer referenceMaxWeightKg;

    @Column(name = "activity_need", length = 20, nullable = false)
    private String activityNeed;
}