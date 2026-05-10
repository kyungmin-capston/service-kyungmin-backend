package com.kyungmin.backend.service_kyungmin_backend.domain.community.service;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityLikeRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityMemberRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityQueryRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityLike;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMember;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMemberRank;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMemberStatus;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunitySortType;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.mapper.CommunityMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.Region;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.RegionDetail;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.repository.RegionDetailRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.repository.RegionRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CommunityService {
    private final CommunityLikeRepository communityLikeRepository;
    private final CommunityMapper communityMapper;
    private final CommunityRepository communityRepository;
    private final RegionRepository regionRepository;
    private final RegionDetailRepository regionDetailRepository;
    private final UserRepository userRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final CommunityQueryRepository communityQueryRepository;

    // 커뮤니티 생성
    public CommunityDTO createCommunity(CommunityCreateDTO request) {
        Community community = new Community();
        community.setCommunityName(request.getCommunityName());
        community.setIntroduce(request.getIntroduce());
        community.setSimpleIntroduce(request.getSimpleIntroduce());
        Region region = regionRepository.findById(request.getRegionId())
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 regionId입니다."));
        community.setRegion(region);
        if (request.getRegionDetailId() != null) {
            RegionDetail regionDetail = regionDetailRepository.findById(request.getRegionDetailId())
                    .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 regionDetailId입니다."));
            community.setRegionDetail(regionDetail);
        }
        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 userId입니다."));
            community.setCreator(user);
        }
        communityRepository.save(community);
        
        CommunityMember communityMember = new CommunityMember();
        communityMember.setCommunity(community);
        communityMember.setUser(community.getCreator());
        communityMember.setRank(CommunityMemberRank.ADMIN); // 생성자는 ADMIN 권한 부여
        communityMember.setStatus(CommunityMemberStatus.APPROVED); // 생성자는 바로 ACTIVE 상태
        communityMemberRepository.save(communityMember); // 커뮤니티 멤버 저장
        return communityMapper.toResponse(community);
    }

    // 커뮤니티 수정
    public CommunityDTO updateCommunity(Integer communityId, CommunityCreateDTO request) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 communityId입니다."));
        community.setCommunityName(request.getCommunityName());
        community.setIntroduce(request.getIntroduce());
        community.setSimpleIntroduce(request.getSimpleIntroduce());
        Region region = regionRepository.findById(request.getRegionId())
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 regionId입니다."));
        community.setRegion(region);
        if (request.getRegionDetailId() != null) {
            RegionDetail regionDetail = regionDetailRepository.findById(request.getRegionDetailId())
                    .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 regionDetailId입니다."));
            community.setRegionDetail(regionDetail);
        }
        communityRepository.save(community);
        return communityMapper.toResponse(community);
    }

    // 커뮤니티 삭제
    public void deleteCommunity(Integer communityId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 communityId입니다."));
        community.setDeletedAt(LocalDateTime.now());
        communityRepository.save(community);
    }

    // 커뮤니티 단건 조회
    public CommunityDTO getCommunity(Integer communityId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 communityId입니다."));
                CommunityDTO communityDTO = communityMapper.toResponse(community);
                Long likeCount = communityRepository.countByCommunityId(communityId);
                communityDTO.setLikeCount(likeCount);
                boolean likedByUser = communityLikeRepository.existsByCommunity_IdAndUser_Id(communityId, 1);  //하드 코딩 로그인시 변경  
                communityDTO.setLiked(likedByUser);
                return communityDTO;
    }

    // 커뮤니티 전체 조회
    public Page<CommunityDTO> getCommunities(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return communityRepository.findByDeletedAtIsNull(pageRequest)
                .map(communityMapper::toResponse);
    }

    // 지역별 커뮤니티 조회
    public Page<CommunityDTO> getCommunitiesByRegion(Integer regionId, Integer regionDetailId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        if (regionDetailId != null) {
            RegionDetail regionDetail = regionDetailRepository.findById(regionDetailId)
                    .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 regionDetailId입니다."));
            return communityRepository.findByRegionDetailAndDeletedAtIsNull(regionDetail, pageRequest)
                    .map(communityMapper::toResponse);
        }
        Region region = regionRepository.findById(regionId)
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 regionId입니다."));
        return communityRepository.findByRegionAndDeletedAtIsNull(region, pageRequest)
                .map(communityMapper::toResponse);

    }

    // 커뮤니티 좋아요 토글

    public void toggleLike(Integer communityId, Integer userId) {
    Optional<CommunityLike> like = communityLikeRepository.findByCommunity_IdAndUser_Id(communityId, userId);
    if (like.isPresent()) {
        communityLikeRepository.delete(like.get()); // 좋아요 취소
    } else {
        CommunityLike communityLike = new CommunityLike();
        communityLike.setCommunity(communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 communityId입니다.")));
        communityLike.setUser(userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 userId입니다.")));
        communityLikeRepository.save(communityLike); // 좋아요 추가
    }
}
    // 커뮤니티 좋아요 순 조회
        public Page<CommunityDTO> getCommunitiesByLikes(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return communityRepository.findCommunityLikeRank(pageRequest)
                .map(result -> {
                    Integer communityId = (Integer) result[0];
                    return communityRepository.findById(communityId)
                            .map(communityMapper::toResponse)
                            .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 communityId입니다."));
        });
    }
    // 커뮤니티 좋아요 수 조회
    public Long getLikeCount(Integer communityId) {
        return communityRepository.countByCommunityId(communityId);
    }
    // 유저별 커뮤니티 조회(내가 가입한 커뮤니티)
        public Page<CommunityDTO> getCommunitiesByUser(Integer userId, int page, int size) {
                PageRequest pageRequest = PageRequest.of(page, size);
                return communityMemberRepository.findByUserId(userId, pageRequest)
                        .map(communityMember -> communityMapper.toResponse(communityMember.getCommunity()));
        }
    
        // 커뮤니티 검색
        public Page<CommunityDTO> searchCommunities(Integer userId, Integer regionId, Integer regionDetailId, String keyword, CommunitySortType sortType, int page, int size) {
                PageRequest pageRequest = PageRequest.of(page, size);
                return communityQueryRepository.searchCommunities(userId, regionId, regionDetailId, keyword, sortType, pageRequest)
                        .map(result -> {
                                Integer communityId = result.getId();
                                CommunityDTO dto = communityRepository.findById(communityId)
                                        .map(communityMapper::toResponse)
                                        .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 communityId입니다."));
                                dto.setLikeCount(result.getLikeCount());
                                dto.setLiked(Boolean.TRUE.equals(result.getIsLiked()));
                                return dto;
                        });
        }
}
