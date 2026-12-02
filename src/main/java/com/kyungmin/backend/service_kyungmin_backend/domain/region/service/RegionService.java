package com.kyungmin.backend.service_kyungmin_backend.domain.region.service;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.util.List;

import org.springframework.stereotype.Service;

import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.Region;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.RegionDetail;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.mapper.RegionMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.repository.RegionDetailRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.repository.RegionRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class RegionService {
    private final RegionRepository regionRepository;
    private final RegionDetailRepository regionDetailRepository;
    private final RegionMapper regionMapper;
    //지역생성
    public RegionDTO createRegion(RegionCreateDTO request) {
        Region region = new Region();
        region.setRegionName(request.getRegionName());
        Region savedRegion = regionRepository.save(region);
        return regionMapper.toResponse(savedRegion);
    }
    //상세 지역 생성
    public RegionDetailDTO createRegionDetail(Integer regionId, String regionDetailName) {
        Region region = regionRepository.findByIdAndDeletedAtIsNull(regionId)
                .orElseThrow(() -> new RuntimeException("Region not found with id: " + regionId));

        RegionDetail regionDetail = new RegionDetail();
        regionDetail.setRegion(region);
        regionDetail.setRegionDetailName(regionDetailName);
        regionDetailRepository.save(regionDetail);

        return regionMapper.toDetailResponse(regionDetail);
    }
    //지역수정
    public RegionDTO updateRegion(Integer regionId, String regionName) {
        Region region = regionRepository.findByIdAndDeletedAtIsNull(regionId)
                .orElseThrow(() -> new RuntimeException("Region not found with id: " + regionId));

        region.setRegionName(regionName);
        Region updatedRegion = regionRepository.save(region);
        return regionMapper.toResponse(updatedRegion);
    }
    //상세지역 수정
    public RegionDetailDTO updateRegionDetail(Integer regionDetailId, String regionDetailName) {
        RegionDetail regionDetail = regionDetailRepository.findByIdAndDeletedAtIsNull(regionDetailId)
                .orElseThrow(() -> new RuntimeException("Region Detail not found with id: " + regionDetailId));

        regionDetail.setRegionDetailName(regionDetailName);
        RegionDetail updatedRegionDetail = regionDetailRepository.save(regionDetail);
        return regionMapper.toDetailResponse(updatedRegionDetail);
    }
    //지역삭제
    public void deleteRegion(Integer regionId) {
        Region region = regionRepository.findByIdAndDeletedAtIsNull(regionId)
                .orElseThrow(() -> new RuntimeException("Region not found with id: " + regionId));

        region.setDeletedAt(DateTimeConverter.now());
        regionRepository.save(region);
    }
    //상세지역 삭제
    public void deleteRegionDetail(Integer regionDetailId) {
        RegionDetail regionDetail = regionDetailRepository.findByIdAndDeletedAtIsNull(regionDetailId)
                .orElseThrow(() -> new RuntimeException("Region Detail not found with id: " + regionDetailId));

        regionDetail.setDeletedAt(DateTimeConverter.now());
        regionDetailRepository.save(regionDetail);
    }
    //지역 전체 조회
    public List<RegionDTO> getAllRegions() {
        List<Region> regions = regionRepository.findAllByDeletedAtIsNull();
        return regionMapper.toResponseList(regions);
    }
    //지역아이디로 상세 지역 전체 조회
    public List<RegionDetailDTO> getAllRegionDetails(Integer regionId) {
        List<RegionDetail> regionDetails = regionDetailRepository.findByRegion_IdAndDeletedAtIsNull(regionId);
        return regionMapper.toDetailResponseList(regionDetails);
    }
}