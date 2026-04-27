package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommunityDTO {
    private Integer id;
    private String communityName;
    private Integer regionId;
    private Integer regionDetailId;
    private String simpleIntroduce;
    private String introduce;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long likeCount; // 좋아요 수
    private boolean isLiked; // 현재 사용자가 좋아요를 눌렀는지 여부
}
