package com.kyungmin.backend.service_kyungmin_backend.domain.post.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostDto;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;

@Mapper(componentModel = "spring")
public interface PostMapper {

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "communityId", source = "community.id")
    @Mapping(target = "userId", source = "user.id")
    PostDto.Response toResponse(Post post);
}
