package com.kyungmin.backend.service_kyungmin_backend.domain.community.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;

@Mapper(componentModel = "spring")
public interface CommunityMapper {

    @Mapping(target = "regionId", source = "region.id")
    @Mapping(target = "regionDetailId", source = "regionDetail.id")
    @Mapping(target = "imageUrl", source = "imgURL")
    @Mapping(target = "likeCount", ignore = true)
    @Mapping(target = "memberCount", ignore = true)
    @Mapping(target = "liked", ignore = true)
    CommunityDTO toResponse(Community community);


}
