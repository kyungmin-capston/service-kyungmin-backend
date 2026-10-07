package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WalkReportRequestDTO {

    @NotNull(message = "userId는 필수입니다.")
    private Integer userId;

    @NotNull(message = "walkId는 필수입니다.")
    private Integer walkId;
}