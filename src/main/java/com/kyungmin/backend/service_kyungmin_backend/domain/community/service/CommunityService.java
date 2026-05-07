package com.kyungmin.backend.service_kyungmin_backend.domain.community.service;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityLikeRepository;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchCriteriaDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchResultDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityLike;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.mapper.CommunityMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.Region;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.RegionDetail;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.repository.RegionDetailRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.repository.RegionRepository;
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
        communityRepository.save(community);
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
        return communityMapper.toResponse(community);
    }

    // 커뮤니티 전체 조회
    public Page<CommunityDTO> getCommunities(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return communityRepository.findByDeletedAtIsNull(pageRequest)
                .map(communityMapper::toResponse);
    }

    // 커뮤니티 목록 조회 (검색조건 + limit/offset)
    public CommunitySearchResultDTO getCommunities(CommunitySearchCriteriaDTO criteria) {
        int limit = normalizeLimit(criteria.getLimit());
        int offset = normalizeOffset(criteria.getOffset());
        Pageable pageable = PageRequest.of(offset / limit, limit);

        CommunitySearchDTO cond = new CommunitySearchDTO(
                criteria.getRegionId(),
                criteria.getRegionDetailId(),
                criteria.getSearchValue());

        Page<Community> communitiesPage = communityRepository.search(cond, pageable);

        return new CommunitySearchResultDTO(
                communitiesPage.map(communityMapper::toResponse).getContent(),
                communitiesPage.getTotalElements());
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
    // 유저별 커뮤니티 조회(내가 가입한 커뮤니티)

    private int normalizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return 10;
        }
        return limit;
    }

    private int normalizeOffset(Integer offset) {
        if (offset == null || offset < 0) {
            return 0;
        }
        return offset;
    }
}
