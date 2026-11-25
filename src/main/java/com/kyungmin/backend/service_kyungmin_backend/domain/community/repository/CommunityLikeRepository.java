package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityLike;

public interface CommunityLikeRepository extends JpaRepository<CommunityLike, Integer> {
    // 커뮤니티 별 좋아요 수 조회
    int countByCommunity_Id(Integer communityId);

    // 커뮤니티 좋아요 조회 (특정 커뮤니티에 대해 특정 사용자가 좋아요를 눌렀는지 여부)
    Optional<CommunityLike> findByCommunity_IdAndUser_Id(Integer communityId, Integer userId);

    // 커뮤니티 좋아요 조회 (특정 커뮤니티에 대해 특정 사용자가 좋아요를 눌렀는지 여부)
    boolean existsByCommunity_IdAndUser_Id(Integer communityId, Integer userId);

    // 유저가 좋아요한 삭제되지 않은 커뮤니티 목록 조회
    Page<CommunityLike> findByUser_IdAndCommunity_DeletedAtIsNullOrderByCreatedAtDesc(
            Integer userId, Pageable pageable);

}
