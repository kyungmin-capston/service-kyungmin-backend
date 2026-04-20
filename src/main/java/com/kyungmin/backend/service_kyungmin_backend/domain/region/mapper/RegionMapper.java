package com.kyungmin.backend.service_kyungmin_backend.domain.region.mapper;

import org.mapstruct.Mapper;

import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.Region;

@Mapper(componentModel = "spring")
public interface RegionMapper {

    RegionDTO toResponse(Region region);
}
