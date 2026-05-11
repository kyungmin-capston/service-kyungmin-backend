package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommunitySearchConditionDTO {
    private Integer regionId;
    private Integer regionDetailId;
    private String keyword;
    private Integer memberId; // 로그인 유저 id (좋아요 여부 판단용)
}
