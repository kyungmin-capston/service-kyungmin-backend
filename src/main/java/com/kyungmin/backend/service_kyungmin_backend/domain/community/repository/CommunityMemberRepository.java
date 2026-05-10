package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMember;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMemberRank;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMemberStatus;

public interface CommunityMemberRepository extends JpaRepository<CommunityMember, Integer> {
    // 커뮤니티 멤버 단건 조회
    CommunityMember findByCommunityIdAndUserId(Integer communityId, Integer userId);

    // 커뮤니티 멤버 목록 조회
    Page<CommunityMember> findByCommunityId(Integer communityId, Pageable pageable);

    //유저 가입 여부
    boolean existsByCommunityIdAndUserId(Integer communityId, Integer userId);

    //내가 가입한 커뮤니티 목록 조회
    Page<CommunityMember> findByUserId(Integer userId, Pageable pageable);

    // 상태별 멤버 조회
    Page<CommunityMember> findByCommunityIdAndStatus(Integer communityId, CommunityMemberStatus status, Pageable pageable);

    // 권한별 멤버 조회
    Page<CommunityMember> findByCommunityIdAndRank(Integer communityId, CommunityMemberRank rank, Pageable pageable);

    // 커뮤니티 멤버 수 조회
    long countByCommunityId(Integer communityId);
    
}
