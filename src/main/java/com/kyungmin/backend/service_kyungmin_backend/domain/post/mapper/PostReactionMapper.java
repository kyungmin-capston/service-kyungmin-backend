package com.kyungmin.backend.service_kyungmin_backend.domain.post.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostReactionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.PostReaction;

@Mapper(componentModel = "spring")
public interface PostReactionMapper {

    @Mapping(target = "postId", source = "post.id")
    @Mapping(target = "userId", source = "user.id")
    PostReactionDTO toResponse(PostReaction postReaction);
}
