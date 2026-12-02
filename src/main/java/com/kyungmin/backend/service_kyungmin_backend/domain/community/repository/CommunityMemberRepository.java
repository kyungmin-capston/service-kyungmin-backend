package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMember;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberRankEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberStatusEnum;

public interface CommunityMemberRepository extends JpaRepository<CommunityMember, Integer> {
    // 커뮤니티 멤버 단건 조회
    CommunityMember findByCommunityIdAndUserId(Integer communityId, Integer userId);

    // 커뮤니티 멤버 목록 조회 (닉네임 표시를 위해 user를 함께 조회해 N+1을 막는다)
    @EntityGraph(attributePaths = "user")
    Page<CommunityMember> findByCommunityId(Integer communityId, Pageable pageable);

    //유저 가입 여부
    boolean existsByCommunityIdAndUserId(Integer communityId, Integer userId);

    //내가 가입한 커뮤니티 목록 조회
    Page<CommunityMember> findByUserId(Integer userId, Pageable pageable);

    // 상태별 멤버 조회
    @EntityGraph(attributePaths = "user")
    Page<CommunityMember> findByCommunityIdAndStatus(Integer communityId, MemberStatusEnum status, Pageable pageable);

    // 권한별 멤버 조회
    Page<CommunityMember> findByCommunityIdAndRank(Integer communityId, MemberRankEnum rank, Pageable pageable);

    /** 승인된 멤버 중 특정 역할 1명 (소유권 이전 여부 판별용) */
    Optional<CommunityMember> findFirstByCommunityIdAndRankAndStatus(
            Integer communityId,
            MemberRankEnum rank,
            MemberStatusEnum status);

    // 커뮤니티 멤버 수 조회
    long countByCommunityId(Integer communityId);

}
