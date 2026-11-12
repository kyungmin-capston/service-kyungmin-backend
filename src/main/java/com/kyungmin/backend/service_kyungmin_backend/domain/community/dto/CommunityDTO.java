package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import com.kyungmin.backend.service_kyungmin_backend.domain.image.ImageCrop;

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
    private Long likeCount; // 좋아요 수
    private Long memberCount; //멤버 수
    private boolean liked; // 현재 사용자가 좋아요를 눌렀는지 여부
    private String imageUrl; // S3 objectKey 또는 URL
    private ImageCrop imageCrop;
}
