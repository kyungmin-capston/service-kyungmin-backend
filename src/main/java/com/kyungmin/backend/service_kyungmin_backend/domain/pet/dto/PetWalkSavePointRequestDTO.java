package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PetWalkSavePointRequestDTO {
    private Double latitude;
    private Double longitude;
    private Double accuracy;
}
