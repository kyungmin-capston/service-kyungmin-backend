package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserPetDTO {
    private Integer id;
    private Integer userId;
    private String petName;
    private LocalDate petBirth;
    private Integer petWeight;
    private String petBreed;
    private String petImage;
    private String petAllergy;
}
