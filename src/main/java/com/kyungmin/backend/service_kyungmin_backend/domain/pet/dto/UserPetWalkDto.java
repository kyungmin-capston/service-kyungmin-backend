package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class UserPetWalkDto {
    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotNull(message = "petId는 필수입니다.")
        private Integer petId;

        @NotNull(message = "distance는 필수입니다.")
        private Integer distance;

        @NotNull(message = "averageSpeed는 필수입니다.")
        private Integer averageSpeed;

        @NotNull(message = "startAt는 필수입니다.")
        private LocalDateTime startAt;

        @NotNull(message = "endAt는 필수입니다.")
        private LocalDateTime endAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Integer id;
        private Integer petId;
        private Integer distance;
        private Integer averageSpeed;
        private LocalDateTime startAt;
        private LocalDateTime endAt;
    }
}
