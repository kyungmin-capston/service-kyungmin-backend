package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 반려견 산책 세션을 생성하기 위한 요청이다. */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserPetWalkCreateDTO {
    @NotNull(message = "petId는 필수입니다.")
    private Integer petId;

    @NotNull(message = "distance는 필수입니다.")
    @PositiveOrZero(message = "distance는 0 이상이어야 합니다.")
    private Integer distance;

    @NotNull(message = "averageSpeed는 필수입니다.")
    @PositiveOrZero(message = "averageSpeed는 0 이상이어야 합니다.")
    private Integer averageSpeed;

    @NotNull(message = "startAt는 필수입니다.")
    private LocalDateTime startAt;

    @NotNull(message = "endAt는 필수입니다.")
    private LocalDateTime endAt;

    private LocalDate walkDate;

    @JsonIgnore
    @AssertTrue(message = "endAt는 startAt 이후여야 합니다.")
    public boolean isEndAtAfterStartAt() {
        return startAt == null || endAt == null || endAt.isAfter(startAt);
    }
}
