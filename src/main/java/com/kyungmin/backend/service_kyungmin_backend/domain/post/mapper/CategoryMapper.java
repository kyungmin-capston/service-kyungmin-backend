package com.kyungmin.backend.service_kyungmin_backend.domain.post.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.CategoryDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Category;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "communityId", source = "community.id")
    CategoryDTO toResponse(Category category);
}
