package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;

import com.kyungmin.backend.service_kyungmin_backend.domain.image.ImageCrop;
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
    private LocalDate petBirth;
    private Integer petWeight;
    private String petBreed;
    private String petImage;
    private ImageCrop petImageCrop;
    private String petAllergy;
}
