package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberRankEnum;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CommunityDetailDTO {
    private Integer id;
    private String communityName;
    private Integer regionId;
    private Integer regionDetailId;
    private String simpleIntroduce;
    private String introduce;
    private Long likeCount;
    private Long memberCount;
    private Boolean liked;
    private String imgURL; //이미지
    private Boolean joined;
    private MemberRankEnum myRank; //내 역할
    
}
