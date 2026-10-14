package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PetWalkResponseDTO {
    private Integer walkId;
    private Integer petId;
    private Integer distance;
    private Integer averageSpeed;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private LocalDate walkDate;
    private Integer estimatedCaloriesKcal;
    private List<PetWalkPointDTO> points;
}
