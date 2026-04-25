package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CommentUpdateDTO {

    @NotBlank(message = "comment는 필수입니다.")
    private String comment;
}
