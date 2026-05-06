package com.kyungmin.backend.service_kyungmin_backend.domain.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryUpdateDTO {
    @NotBlank(message = "name은 필수입니다.")
    @Size(max = 20, message = "name은 20자 이하여야 합니다.")
    private String name;

    @NotNull(message = "communityId는 필수입니다.")
    private Integer communityId;
}
