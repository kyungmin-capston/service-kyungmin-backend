package com.service_kyungmin_backend.domain.community.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class CommunityLikeDto {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotNull(message = "communityId는 필수입니다.")
        private Integer communityId;

        @NotNull(message = "userId는 필수입니다.")
        private Integer userId;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Integer id;
        private Integer communityId;
        private Integer userId;
        private LocalDateTime createdAt;
    }
}
