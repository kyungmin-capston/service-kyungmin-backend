package com.kyungmin.backend.service_kyungmin_backend.domain.region.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.RegionDetail;

public interface RegionDetailRepository extends JpaRepository<RegionDetail, Integer> {
    // ID로 지역 조회
    Optional<RegionDetail> findByIdAndDeletedAtIsNull(Integer id);
    // 지역 ID로 상세지역 조회
    List<RegionDetail> findByRegion_IdAndDeletedAtIsNull(Integer regionId);
}