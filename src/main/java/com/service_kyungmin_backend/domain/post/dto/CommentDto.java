package com.service_kyungmin_backend.domain.post.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class CommentDto {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotNull(message = "postId는 필수입니다.")
        private Integer postId;

        @NotNull(message = "userId는 필수입니다.")
        private Integer userId;

        private Integer parentCommentId;

        @NotBlank(message = "comment는 필수입니다.")
        private String comment;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Integer id;
        private Integer postId;
        private Integer userId;
        private Integer parentCommentId;
        private String comment;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;
    }
}
