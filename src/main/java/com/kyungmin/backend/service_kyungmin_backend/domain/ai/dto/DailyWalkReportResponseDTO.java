package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDTO;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "하루 산책 통합 리포트")
public record DailyWalkReportResponseDTO(
        Integer petId,
        String petName,
        LocalDateTime date,
        List<UserPetWalkDTO> walks,
        List<WalkReportResponseDTO> walkReports,
        int walkCount,
        long totalDistanceMeters,
        long totalMinutes,
        double averageSpeedKmh,
        @Schema(description = "하루 기준 산책 부담 등급", example = "GOOD")
        String intensityLevel,
        @Schema(description = "하루 산책 예상 칼로리 소모량(kcal). 체중 정보가 없으면 null", example = "51")
        Integer estimatedCaloriesKcal,
        String headline,
        String summary,
        List<String> tips,
        String source,
        String disclaimer) {
}
