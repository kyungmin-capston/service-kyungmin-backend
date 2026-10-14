package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 산책 중 수집한 GPS 좌표 한 건을 저장하는 요청이다. */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PetWalkSavePointRequestDTO {
    private Double latitude;
    private Double longitude;
    private Double accuracy;
}
