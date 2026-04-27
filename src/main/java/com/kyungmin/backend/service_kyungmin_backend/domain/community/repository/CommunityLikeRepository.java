package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityLike;

public interface CommunityLikeRepository extends JpaRepository<CommunityLike, Integer> {
    // 커뮤니티 별 좋아요 수 조회
        int countByCommunity_Id(Integer communityId);
    // 커뮤니티 좋아요 여부 조회
        boolean existsByCommunity_IdAndUser_Id(Integer communityId, Integer userId);
}
