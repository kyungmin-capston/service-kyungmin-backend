package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDTO;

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
        String headline,
        String summary,
        List<String> tips,
        String source,
        String disclaimer) {
}
