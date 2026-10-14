package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 선택한 반려견과 월의 전체 통계 및 날짜별 통계를 반환한다. */
@Getter
@AllArgsConstructor
public class PetWalkSummaryResponseDTO {
    private Integer petId;
    private int year;
    private int month;
    private long walkCount;
    private long totalDistanceMeters;
    private long totalDurationSeconds;
    private double averageSpeedKmh;
    private Integer estimatedCaloriesKcal;
    private List<PetWalkDailySummaryDTO> dailySummaries;
}
