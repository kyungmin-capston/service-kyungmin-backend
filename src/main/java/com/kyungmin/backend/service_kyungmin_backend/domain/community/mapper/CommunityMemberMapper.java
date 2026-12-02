package com.kyungmin.backend.service_kyungmin_backend.domain.community.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityMemberDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMember;

@Mapper(componentModel = "spring")
public interface CommunityMemberMapper {

    @Mapping(target = "communityId", source = "community.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userNickname", source = "user.userNickname")
    CommunityMemberDTO toResponse(CommunityMember communityMember);
}
