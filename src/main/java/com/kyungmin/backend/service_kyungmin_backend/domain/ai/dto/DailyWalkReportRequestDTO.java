package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DailyWalkReportRequestDTO {

    @NotNull(message = "petId는 필수입니다.")
    private Integer petId;

    @NotNull(message = "date는 필수입니다.")
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    @Schema(description = "리포트 날짜 (yyyy-MM-dd)", type = "string", example = "2026-10-28")
    private LocalDateTime date;
}
