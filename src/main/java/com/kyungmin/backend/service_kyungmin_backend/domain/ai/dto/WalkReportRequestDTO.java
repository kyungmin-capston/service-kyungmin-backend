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
// 리포트 생성 요청에는 클라이언트가 계산한 산책 수치 대신 사용자와 산책 식별자만 받습니다.
public class WalkReportRequestDTO {

    // walkId의 소유자 검증에 사용할 사용자 식별자입니다.
    @NotNull(message = "userId는 필수입니다.")
    private Integer userId;

    // 서버가 원본 산책 데이터를 조회할 때 사용할 식별자입니다.
    @NotNull(message = "walkId는 필수입니다.")
    private Integer walkId;
}