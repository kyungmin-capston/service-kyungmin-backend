package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import java.time.LocalDateTime;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberRankEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommunityMemberDTO {
    private Integer id;
    private Integer communityId;
    private Integer userId;
    private String userNickname;
    private MemberRankEnum rank;
    private MemberStatusEnum status;
    private LocalDateTime approvedAt;
}
