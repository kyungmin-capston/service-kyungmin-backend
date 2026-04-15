package com.service_kyungmin_backend.domain.community.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.service_kyungmin_backend.domain.community.dto.CommunityDto;
import com.service_kyungmin_backend.domain.community.entity.Community;

@Mapper(componentModel = "spring")
public interface CommunityMapper {

    @Mapping(target = "regionId", source = "region.id")
    CommunityDto.Response toResponse(Community community);
}
