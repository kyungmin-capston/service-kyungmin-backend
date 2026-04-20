package com.kyungmin.backend.service_kyungmin_backend.domain.region.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RegionCreateDTO {
    @NotBlank(message = "regionName은 필수입니다.")
    @Size(max = 20, message = "regionName은 20자 이하여야 합니다.")
    private String regionName;

    @Size(max = 20, message = "regionDetailName은 20자 이하여야 합니다.")
    private String regionDetailName;
}
