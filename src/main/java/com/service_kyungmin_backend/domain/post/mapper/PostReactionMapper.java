package com.service_kyungmin_backend.domain.post.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.service_kyungmin_backend.domain.post.dto.PostReactionDto;
import com.service_kyungmin_backend.domain.post.entity.PostReaction;

@Mapper(componentModel = "spring")
public interface PostReactionMapper {

    @Mapping(target = "postId", source = "post.id")
    @Mapping(target = "userId", source = "user.id")
    PostReactionDto.Response toResponse(PostReaction postReaction);
}
