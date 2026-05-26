package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostCreateDTO {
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
    private List<String> images;
}
