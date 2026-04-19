package com.kyungmin.backend.service_kyungmin_backend.domain.region.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class RegionDto {
    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "regionName은 필수입니다.")
        @Size(max = 20, message = "regionName은 20자 이하여야 합니다.")
        private String regionName;

        @Size(max = 20, message = "regionDetailName은 20자 이하여야 합니다.")
        private String regionDetailName;
    }
    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Integer id;
        private String regionName;
        private String regionDetailName;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;
    }
}
