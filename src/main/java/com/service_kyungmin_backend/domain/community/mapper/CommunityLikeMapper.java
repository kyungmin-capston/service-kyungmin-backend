package com.service_kyungmin_backend.domain.community.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.service_kyungmin_backend.domain.community.dto.CommunityLikeDto;
import com.service_kyungmin_backend.domain.community.entity.CommunityLike;

@Mapper(componentModel = "spring")
public interface CommunityLikeMapper {

    @Mapping(target = "communityId", source = "community.id")
    @Mapping(target = "userId", source = "user.id")
    CommunityLikeDto.Response toResponse(CommunityLike communityLike);
}
