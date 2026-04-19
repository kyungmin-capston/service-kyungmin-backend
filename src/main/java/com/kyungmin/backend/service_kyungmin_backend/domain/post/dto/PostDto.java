package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class PostDto {
    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotNull(message = "categoryId는 필수입니다.")
        private Integer categoryId;

        @NotNull(message = "communityId는 필수입니다.")
        private Integer communityId;

        @NotNull(message = "userId는 필수입니다.")
        private Integer userId;

        @NotBlank(message = "title은 필수입니다.")
        private String title;

        @NotBlank(message = "content는 필수입니다.")
        private String content;

        private String image;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Integer id;
        private Integer categoryId;
        private Integer communityId;
        private Integer userId;
        private String title;
        private String content;
        private String image;
        private Integer viewCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;
    }
}
