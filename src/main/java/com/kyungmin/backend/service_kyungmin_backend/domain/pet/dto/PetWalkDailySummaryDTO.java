package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 하루에 수행한 산책들의 거리, 시간, 속도와 예상 칼로리 합계를 반환한다. */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PetWalkDailySummaryDTO {
    private LocalDate walkDate;
    private Long walkCount;
    private Long totalDistanceMeters;
    private Long totalDurationSeconds;
    private Double averageSpeedKmh;
    private Integer estimatedCaloriesKcal;
}
