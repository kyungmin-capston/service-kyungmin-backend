package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
