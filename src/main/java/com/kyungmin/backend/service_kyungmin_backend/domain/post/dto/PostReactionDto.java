package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class PostReactionDto {
    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "type은 필수입니다.")
        private String type;

        @NotNull(message = "postId는 필수입니다.")
        private Integer postId;

        @NotNull(message = "userId는 필수입니다.")
        private Integer userId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Integer id;
        private String type;
        private Integer postId;
        private Integer userId;
        private LocalDateTime createdAt;
    }
}
