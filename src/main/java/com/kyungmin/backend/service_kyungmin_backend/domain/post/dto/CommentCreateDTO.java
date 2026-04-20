package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CommentCreateDTO {
    @NotNull(message = "postId는 필수입니다.")
    private Integer postId;

    @NotNull(message = "userId는 필수입니다.")
    private Integer userId;

    private Integer parentCommentId;

    @NotBlank(message = "comment는 필수입니다.")
    private String comment;
}
