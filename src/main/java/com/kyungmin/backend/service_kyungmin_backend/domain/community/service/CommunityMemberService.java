package com.kyungmin.backend.service_kyungmin_backend.domain.community.service;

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

    // 커뮤니티 가입
    public CommunityMember joinCommunity(CommunityMemberCreateDTO createDTO) {
        CommunityMember communityMember = new CommunityMember();
        communityMember.setCommunity(communityRepository.findById(createDTO.getCommunityId())
                .orElseThrow(() -> new IllegalArgumentException("Community not found")));
        communityMember.setUser(userRepository.findById(createDTO.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found")));
        communityMember.setRank(MemberRankEnum.MEMBER);
        communityMember.setStatus(MemberStatusEnum.PENDING);
        return communityMemberRepository.save(communityMember);
    }

    // 커뮤니티 탈퇴
    public void leaveCommunity(Integer communityId, Integer userId) {
        CommunityMember communityMember = communityMemberRepository.findByCommunityIdAndUserId(communityId, userId);
        if (communityMember == null) {
            throw new IllegalArgumentException("Community member not found");
        }
        communityMember.setStatus(MemberStatusEnum.LEFT);
        communityMember.setRank(MemberRankEnum.MEMBER);
        communityMemberRepository.save(communityMember);
    }

    // 커뮤니티 멤버 승인
    public void approveMember(Integer communityId, Integer userId) {
        CommunityMember communityMember = communityMemberRepository.findByCommunityIdAndUserId(communityId, userId);
        if (communityMember == null) {
            throw new IllegalArgumentException("Community member not found");
        }
        communityMember.setStatus(MemberStatusEnum.APPROVED);
        communityMemberRepository.save(communityMember);
    }

    // 커뮤니티 멤버 거절
    public void rejectMember(Integer communityId, Integer userId) {
        CommunityMember communityMember = communityMemberRepository.findByCommunityIdAndUserId(communityId, userId);
        if (communityMember == null) {
            throw new IllegalArgumentException("Community member not found");
        }
        communityMember.setStatus(MemberStatusEnum.REJECTED);
        communityMemberRepository.save(communityMember);
    }

    // 커뮤니티 멤버 강퇴
    public void kickMember(Integer communityId, Integer userId) {
        CommunityMember communityMember = communityMemberRepository.findByCommunityIdAndUserId(communityId, userId);
        if (communityMember == null) {
            throw new IllegalArgumentException("Community member not found");
        }
        communityMember.setStatus(MemberStatusEnum.KICKED);
        communityMemberRepository.save(communityMember);
    }
    //커뮤니티 멤버 상태 변경
    public void changeMemberStatus(
            Integer communityId,
            Integer userId,
            MemberStatusEnum status) {
        CommunityMember communityMember = communityMemberRepository.findByCommunityIdAndUserId(communityId, userId);

        if (communityMember == null) {
            throw new IllegalArgumentException("Community member not found");
        }

        communityMember.setStatus(status);

        // 필요한 경우 추가 처리
        if (status == MemberStatusEnum.LEFT) {
            communityMember.setRank(MemberRankEnum.MEMBER);
        }

        communityMemberRepository.save(communityMember);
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

    // 커뮤니티 승인된 멤버 리스트 조회
    public Page<CommunityMember> getApprovedCommunityMembers(Integer communityId, Pageable pageable) {
        return communityMemberRepository.findByCommunityIdAndStatus(communityId, MemberStatusEnum.APPROVED,
                pageable);
    }

    // 커뮤니티 가입대기 멤버 리스트 조회
    public Page<CommunityMember> getPendingCommunityMembers(Integer communityId, Pageable pageable) {
        return communityMemberRepository.findByCommunityIdAndStatus(communityId, MemberStatusEnum.PENDING,
                pageable);
    }

    // 커뮤니티 멤버 리스트 조회
    public Page<CommunityMember> getCommunityMembers(Integer communityId, Pageable pageable) {
        return communityMemberRepository.findByCommunityId(communityId, pageable);
    }
}
