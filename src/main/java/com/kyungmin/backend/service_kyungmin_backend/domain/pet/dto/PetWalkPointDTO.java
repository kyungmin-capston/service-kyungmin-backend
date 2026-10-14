package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 저장된 산책 GPS 좌표를 반환하는 응답이다. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PetWalkPointDTO {
    private Long id;
    private Double latitude;
    private Double longitude;
    private Double accuracy;
}
