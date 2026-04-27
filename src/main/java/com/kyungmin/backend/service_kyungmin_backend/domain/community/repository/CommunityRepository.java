package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.Region;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.RegionDetail;

public interface CommunityRepository extends JpaRepository<Community, Integer>, CommunityRepositoryCustom {
    //커뮤니티 단건 조회
    Optional<Community> findByIdAndDeletedAtIsNull(Integer id);
    //커뮤니티 전체 조회
    Page<Community> findByDeletedAtIsNull(Pageable pageable);

    //지역별 커뮤니티 조회
    Page<Community> findByRegionAndDeletedAtIsNull(Region region,Pageable pageable);
    //지역상세별 커뮤니티 조회
    Page<Community> findByRegionDetailAndDeletedAtIsNull(RegionDetail regionDetail,Pageable pageable);
}
