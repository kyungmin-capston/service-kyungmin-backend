package com.kyungmin.backend.service_kyungmin_backend.domain.community.service;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityMemberCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;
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
        // PENDING 상태면 이미 가입 신청 중
        if (existingMember != null
                && existingMember.getStatus() == MemberStatusEnum.PENDING) {
            throw new IllegalArgumentException(
                    "You have already applied to join this community");
        }
        // KICKED 상태면 재가입 거절
        if (existingMember != null
                && existingMember.getStatus() == MemberStatusEnum.KICKED) {
            throw new IllegalArgumentException(
                    "You have been kicked from this community and cannot rejoin");
        }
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
            existingMember.setAppliedAt(DateTimeConverter.now());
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
        communityMember.setAppliedAt(DateTimeConverter.now());
        return communityMemberRepository.save(communityMember);
    }

    // 커뮤니티 탈퇴
    public CommunityMember leaveCommunity(Integer communityId, Integer userId) {
        CommunityMember member = getMemberOrThrow(communityId, userId);
        if (member.getRank() == MemberRankEnum.OWNER) {
            throw new IllegalArgumentException(
                    "Owner cannot leave the community. Transfer ownership first.");
        }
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
    public void changeMemberRank(
            Integer communityId,
            Integer requesterUserId,
            Integer targetUserId,
            MemberRankEnum newRank) {
        CommunityMember requester = getMemberOrThrow(communityId, requesterUserId);
        CommunityMember target = getMemberOrThrow(communityId, targetUserId);

        if (target.getStatus() != MemberStatusEnum.APPROVED) {
            throw new IllegalArgumentException("Only approved members can have their rank changed");
        }

        if (newRank == MemberRankEnum.OWNER) {
            transferOwnership(communityId, requester, target);
            return;
        }

        if (target.getRank() == MemberRankEnum.OWNER) {
            throw new IllegalArgumentException(
                    "Owner rank cannot be changed directly. Transfer ownership instead.");
        }

        if (newRank == MemberRankEnum.ADMIN && requester.getRank() != MemberRankEnum.OWNER) {
            throw new IllegalArgumentException("Only the owner can assign admin role");
        }

        target.setRank(newRank);
        communityMemberRepository.save(target);
    }

    /** 소유권 이전: 모임당 1회, 현재 소유자만 가능 (이전 여부 = 현재 소유자 ≠ 모임 생성자) */
    private void transferOwnership(
            Integer communityId,
            CommunityMember requester,
            CommunityMember newOwner) {
        if (requester.getRank() != MemberRankEnum.OWNER) {
            throw new IllegalArgumentException("Only the current owner can transfer ownership");
        }
        if (requester.getUser().getId().equals(newOwner.getUser().getId())) {
            throw new IllegalArgumentException("Cannot transfer ownership to yourself");
        }

        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("Community not found"));

        if (hasOwnershipBeenTransferred(communityId, community)) {
            throw new IllegalArgumentException(
                    "Ownership has already been transferred in this community");
        }

        // 이전 소유자(요청자) → MEMBER
        requester.setRank(MemberRankEnum.MEMBER);
        communityMemberRepository.save(requester);

        newOwner.setRank(MemberRankEnum.OWNER);
        communityMemberRepository.save(newOwner);
    }

    /**
     * 이 모임(communityId)에서만 판별 — 다른 모임의 소유 여부와 무관.
     * 승인된 현재 소유자가 이 모임의 생성자가 아니면 이미 1회 이전된 상태.
     */
    private boolean hasOwnershipBeenTransferred(Integer communityId, Community community) {
        if (community.getCreator() == null) {
            return false;
        }
        Integer creatorId = community.getCreator().getId();

        return communityMemberRepository
                .findFirstByCommunityIdAndRankAndStatus(
                        communityId,
                        MemberRankEnum.OWNER,
                        MemberStatusEnum.APPROVED)
                .map(owner -> !creatorId.equals(owner.getUser().getId()))
                .orElse(false);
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
