package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class UserPetDto {
    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotNull(message = "userId는 필수입니다.")
        private Integer userId;

        @NotBlank(message = "petName은 필수입니다.")
        @Size(max = 10, message = "petName은 10자 이하여야 합니다.")
        private String petName;

        private LocalDateTime petBirth;
        private Integer petWeight;
        private String petImage;
        private String petAllergy;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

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
}
