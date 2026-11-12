package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;

import com.kyungmin.backend.service_kyungmin_backend.domain.image.ImageCrop;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserPetUpdateDTO {
    @Size(max = 10, message = "petName은 10자 이하여야 합니다.")
    private String petName;
    private LocalDate petBirth;
    private Integer petWeight;
    @Size(max = 80, message = "petBreed은 80자 이하여야 합니다.")
    private String petBreed;
    private String petImage;
    private ImageCrop petImageCrop;
    private String petAllergy;
}
