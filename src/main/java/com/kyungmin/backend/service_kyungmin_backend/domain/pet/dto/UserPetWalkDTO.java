package com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 반려견 산책 기록의 기본 정보를 반환하는 응답이다. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserPetWalkDTO {
    private Integer id;
    private Integer petId;
    private Integer distance;
    private Integer averageSpeed;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private LocalDate walkDate;
}
