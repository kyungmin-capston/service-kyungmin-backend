package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PetWalkDailySummaryDTO {
    private LocalDate walkDate;
    private long walkCount;
    private long totalDistanceMeters;
    private long totalDurationSeconds;
    private double averageSpeedKmh;
    private Integer estimatedCaloriesKcal;
}
