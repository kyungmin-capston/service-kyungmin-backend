package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDateTime;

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
    private LocalDateTime petBirth;
    private Integer petWeight;
    private String petImage;
    private String petAllergy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
