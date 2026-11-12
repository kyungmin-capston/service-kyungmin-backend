package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.kyungmin.backend.service_kyungmin_backend.domain.image.ImageCrop;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommunitySearchDTO {
    private Integer id;
    private String communityName;
    private Integer regionId;
    private Integer regionDetailId;
    private String simpleIntroduce;
    private String introduce;
    private Long likeCount;
    private Long memberCount;
    private Boolean liked;
    private String imageUrl;
    private ImageCrop imageCrop;
}
