package com.kyungmin.backend.service_kyungmin_backend.domain.post.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;

@Mapper(componentModel = "spring")
public interface PostMapper {

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "communityId", source = "community.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "communityName", ignore = true)
    @Mapping(target = "authorNickname", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "likeCount", ignore = true)
    @Mapping(target = "dislikeCount", ignore = true)
    @Mapping(target = "myReactionType", ignore = true)
    PostDTO toResponse(Post post);
}
