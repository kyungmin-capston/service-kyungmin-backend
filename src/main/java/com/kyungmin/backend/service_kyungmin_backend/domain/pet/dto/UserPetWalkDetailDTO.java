package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "반려견 기준 산책 부담 레벨", example = "GOOD")
    private String level;
    @Schema(description = "예상 칼로리 소모량(kcal). 체중 정보가 없으면 null", example = "19")
    private Integer estimatedCaloriesKcal;
    private List<PetWalkPointDTO> points;
}
