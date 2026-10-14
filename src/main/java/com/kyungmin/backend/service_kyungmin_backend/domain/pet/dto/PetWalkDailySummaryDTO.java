package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 하루에 수행한 산책들의 거리, 시간, 속도와 예상 칼로리 합계를 반환한다. */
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
