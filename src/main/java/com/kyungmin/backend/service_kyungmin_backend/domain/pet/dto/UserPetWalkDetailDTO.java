package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 산책 기본 정보, 예상 칼로리와 전체 GPS 경로를 반환하는 상세 응답이다. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserPetWalkDetailDTO {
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
