package com.kyungmin.backend.service_kyungmin_backend.domain.region.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.Region;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.RegionDetail;

@Mapper(componentModel = "spring")
public interface RegionMapper {
    @Mapping(target = "regionDetails", source = "regionDetails")
    RegionDTO toResponse(Region region);
    
    List<RegionDTO> toResponseList(List<Region> regions);
    
    RegionDetailDTO toDetailResponse(RegionDetail regionDetail);
    
    List<RegionDetailDTO> toDetailResponseList(List<RegionDetail> regionDetails);
}
