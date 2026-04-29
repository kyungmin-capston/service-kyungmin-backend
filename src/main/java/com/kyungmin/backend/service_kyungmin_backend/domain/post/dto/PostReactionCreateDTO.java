package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.type.PostReactionType;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PostReactionCreateDTO {
    @NotNull(message = "type은 필수입니다.")
    private PostReactionType type;

    @NotNull(message = "postId는 필수입니다.")
    private Integer postId;

    @NotNull(message = "userId는 필수입니다.")
    private Integer userId;
}
