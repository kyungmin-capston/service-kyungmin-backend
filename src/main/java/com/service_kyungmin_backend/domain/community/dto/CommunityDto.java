package com.service_kyungmin_backend.domain.community.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class CommunityDto {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "communityName은 필수입니다.")
        private String communityName;

        @NotNull(message = "regionId는 필수입니다.")
        private Integer regionId;

        @NotBlank(message = "simpleIntroduce는 필수입니다.")
        @Size(max = 50, message = "simpleIntroduce는 50자 이하여야 합니다.")
        private String simpleIntroduce;

        @NotBlank(message = "introduce는 필수입니다.")
        private String introduce;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Integer id;
        private String communityName;
        private Integer regionId;
        private String simpleIntroduce;
        private String introduce;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;
    }
}
package com.service_kyungmin_backend.domain.community.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class CommunityDto {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "communityName은 필수입니다.")
        private String communityName;

        @NotNull(message = "regionId는 필수입니다.")
        private Integer regionId;

        @NotBlank(message = "simpleIntroduce는 필수입니다.")
        @Size(max = 50, message = "simpleIntroduce는 50자 이하여야 합니다.")
        private String simpleIntroduce;

        @NotBlank(message = "introduce는 필수입니다.")
        private String introduce;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Integer id;
        private String communityName;
        private Integer regionId;
        private String simpleIntroduce;
        private String introduce;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;
    }
}
