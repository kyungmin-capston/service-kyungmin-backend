package com.kyungmin.backend.service_kyungmin_backend.domain.community.service;



import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityMemberCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMember;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMemberRank;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMemberStatus;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;

public class CommunityMemberService {
    CommunityRepository communityRepository;
    UserRepository userRepository;
    // 커뮤니티 가입
    public CommunityMember joinCommunity(CommunityMemberCreateDTO createDTO) {

        CommunityMember communityMember = new CommunityMember();
        communityMember.setCommunity(communityRepository.findById(createDTO.getCommunityId()).orElseThrow(() -> new IllegalArgumentException("Community not found")));
        communityMember.setUser(userRepository.findById(createDTO.getUserId()).orElseThrow(() -> new IllegalArgumentException("User not found")));
        communityMember.setRank(CommunityMemberRank.MEMBER); 
        communityMember.setStatus(CommunityMemberStatus.PENDING);
        return communityMember;
    }
}
