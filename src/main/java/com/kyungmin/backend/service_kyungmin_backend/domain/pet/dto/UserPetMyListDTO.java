package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserPetMyListDTO {
    private Integer id;
    private Integer userId;
    private String petName;
    private String petImage;
}
