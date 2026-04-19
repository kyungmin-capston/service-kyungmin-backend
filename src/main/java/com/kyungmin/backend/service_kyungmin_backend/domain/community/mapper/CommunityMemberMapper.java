package com.kyungmin.backend.service_kyungmin_backend.domain.community.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityMemberDto;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMember;

@Mapper(componentModel = "spring")
public interface CommunityMemberMapper {

    @Mapping(target = "communityId", source = "community.id")
    @Mapping(target = "userId", source = "user.id")
    CommunityMemberDto.Response toResponse(CommunityMember communityMember);
}
