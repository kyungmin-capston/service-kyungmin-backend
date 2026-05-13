package com.kyungmin.backend.service_kyungmin_backend.domain.community.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityMemberCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMember;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberRankEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberStatusEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityMemberRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CommunityMemberService {
    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;
    private final CommunityMemberRepository communityMemberRepository;

    private CommunityMember getMemberOrThrow(Integer communityId, Integer userId) {
        CommunityMember member = communityMemberRepository.findByCommunityIdAndUserId(communityId, userId);

        if (member == null) {
            throw new IllegalArgumentException("Community member not found");
        }

        return member;
    }

    // 커뮤니티 가입
    public CommunityMember joinCommunity(CommunityMemberCreateDTO createDTO) {
        CommunityMember existingMember = communityMemberRepository.findByCommunityIdAndUserId(
                createDTO.getCommunityId(),
                createDTO.getUserId());

        // 이미 가입 중인 상태면 예외
        if (existingMember != null
                && existingMember.getStatus() != MemberStatusEnum.LEFT) {

            throw new IllegalArgumentException(
                    "Community already has member");
        }

        // LEFT 상태면 재가입 처리
        if (existingMember != null
                && existingMember.getStatus() == MemberStatusEnum.LEFT) {
            existingMember.setStatus(MemberStatusEnum.PENDING);
            existingMember.setAppliedAt(LocalDateTime.now());
            existingMember.setLeftAt(null);
            return communityMemberRepository.save(existingMember);
        }
        CommunityMember communityMember = new CommunityMember();
        communityMember.setCommunity(communityRepository.findById(createDTO.getCommunityId())
                .orElseThrow(() -> new IllegalArgumentException("Community not found")));
        communityMember.setUser(userRepository.findById(createDTO.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found")));
        communityMember.setRank(MemberRankEnum.MEMBER);
        communityMember.setStatus(MemberStatusEnum.PENDING);
        communityMember.setAppliedAt(LocalDateTime.now());
        return communityMemberRepository.save(communityMember);
    }

    // 커뮤니티 탈퇴
    public CommunityMember leaveCommunity(Integer communityId, Integer userId) {
        CommunityMember member = getMemberOrThrow(communityId, userId);
        member.leave();
        return member;
    }

    // 유저 승인
    public CommunityMember approveMember(Integer communityId, Integer userId) {
        CommunityMember member = getMemberOrThrow(communityId, userId);
        member.approve();
        return member;
    }

    // 유저 거절
    public CommunityMember rejectMember(Integer communityId, Integer userId) {
        CommunityMember member = getMemberOrThrow(communityId, userId);
        member.reject();
        return member;
    }

    // 유저 강퇴
    public CommunityMember kickMember(Integer communityId, Integer userId) {
        CommunityMember member = getMemberOrThrow(communityId, userId);
        member.kick();
        return member;
    }

    // 커뮤니티 멤버 권한 변경
    public void changeMemberRank(Integer communityId, Integer userId, MemberRankEnum newRank) {
        CommunityMember communityMember = communityMemberRepository.findByCommunityIdAndUserId(communityId, userId);
        if (communityMember == null) {
            throw new IllegalArgumentException("Community member not found");
        }
        communityMember.setRank(newRank);
        communityMemberRepository.save(communityMember);
    }

    // 상태별 멤버리스트 조회
    public Page<CommunityMember> getCommunityMembers(
            Integer communityId,
            MemberStatusEnum status,
            Pageable pageable) {

        if (status == null) {
            return communityMemberRepository.findByCommunityId(communityId, pageable);
        }

        return communityMemberRepository.findByCommunityIdAndStatus(
                communityId,
                status,
                pageable);
    }
}
