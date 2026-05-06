package com.kyungmin.backend.service_kyungmin_backend.domain.category.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.category.dto.CategoryDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.entity.Category;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "communityId", source = "community.id")
    CategoryDTO toResponse(Category category);
}
