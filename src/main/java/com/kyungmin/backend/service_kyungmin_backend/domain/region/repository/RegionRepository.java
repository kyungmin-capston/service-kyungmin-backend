package com.kyungmin.backend.service_kyungmin_backend.domain.region.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.Region;

public interface RegionRepository extends JpaRepository<Region, Integer> {
    // ID로 지역 조회
    Optional<Region> findByIdAndDeletedAtIsNull(Integer id);
    // 전체 지역 조회
    List<Region> findAllByDeletedAtIsNull();
}