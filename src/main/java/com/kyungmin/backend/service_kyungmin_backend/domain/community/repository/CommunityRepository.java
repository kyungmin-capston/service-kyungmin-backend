package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.Region;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.RegionDetail;

public interface CommunityRepository extends JpaRepository<Community, Integer>, CommunityRepositoryCustom {
    // 커뮤니티 단건 조회
    Optional<Community> findByIdAndDeletedAtIsNull(Integer id);

    // 커뮤니티 전체 조회
    Page<Community> findByDeletedAtIsNull(Pageable pageable);

    // 지역별 커뮤니티 조회
    Page<Community> findByRegionAndDeletedAtIsNull(Region region, Pageable pageable);

    // 지역상세별 커뮤니티 조회
    Page<Community> findByRegionDetailAndDeletedAtIsNull(RegionDetail regionDetail, Pageable pageable);

    // 커뮤니티 이름으로 검색
    // 커뮤니티 좋아요 순 정렬
    @Query("""
                        SELECT c.id, COUNT(l)
            FROM Community c
            LEFT JOIN CommunityLike l ON l.community = c
            WHERE c.deletedAt IS NULL
            GROUP BY c.id
            ORDER BY COUNT(l) DESC
                    """)
    Page<Object[]> findCommunityLikeRank(Pageable pageable);

    // 커뮤니티 좋아요 수 조회
    @Query("""
                SELECT COUNT(l)
                FROM CommunityLike l
                WHERE l.community.id = :communityId
            """)
    Long countByCommunityId(@Param("communityId") Integer communityId);
}
