package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserPetWalkCreateDTO {
    @NotNull(message = "petId는 필수입니다.")
    private Integer petId;

    @NotNull(message = "distance는 필수입니다.")
    private Integer distance;

    @NotNull(message = "averageSpeed는 필수입니다.")
    private Integer averageSpeed;

    @NotNull(message = "startAt는 필수입니다.")
    private LocalDateTime startAt;

    @NotNull(message = "endAt는 필수입니다.")
    private LocalDateTime endAt;

    private LocalDate walkDate;
}
