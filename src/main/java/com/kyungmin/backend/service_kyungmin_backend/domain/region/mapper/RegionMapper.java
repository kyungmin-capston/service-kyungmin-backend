package com.kyungmin.backend.service_kyungmin_backend.domain.region.mapper;

import org.mapstruct.Mapper;

import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionDto;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.Region;

@Mapper(componentModel = "spring")
public interface RegionMapper {

    RegionDto.Response toResponse(Region region);
}
