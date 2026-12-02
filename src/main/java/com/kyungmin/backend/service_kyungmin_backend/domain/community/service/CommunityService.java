package com.kyungmin.backend.service_kyungmin_backend.domain.community.service;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityLikeRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityMemberRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityQueryRepository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityLike;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMember;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberRankEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberStatusEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.SortTypeEnum;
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

        private PageRequest pageRequest(int page, int size) {
                return PageRequest.of(page, size);
        }

        private Region findRegion(Integer regionId) {
                return regionRepository.findById(regionId)
                                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 regionId입니다."));
        }

        private RegionDetail findRegionDetail(Integer regionDetailId) {
                return regionDetailRepository.findById(regionDetailId)
                                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 regionDetailId입니다."));
        }

        private User findUser(Integer userId) {
                return userRepository.findById(userId)
                                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 userId입니다."));
        }

        private Community findActiveCommunity(Integer communityId) {
                return communityRepository.findByIdAndDeletedAtIsNull(communityId)
                                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 communityId입니다."));
        }

        private void addCreatorAsAdminMember(Community community) {
                CommunityMember communityMember = new CommunityMember();
                communityMember.setCommunity(community);
                communityMember.setUser(community.getCreator());
                communityMember.setRank(MemberRankEnum.OWNER); // 생성자는 소유자
                communityMember.setStatus(MemberStatusEnum.APPROVED); // 생성자는 바로 ACTIVE 상태
                communityMemberRepository.save(communityMember);
        }

        // 커뮤니티 생성
        public CommunityDTO createCommunity(CommunityCreateDTO request) {
                if (request.getUserId() == null) {
                        throw new IllegalArgumentException("커뮤니티 생성자 userId는 필수입니다.");
                }

                Community community = new Community();
                community.setCommunityName(request.getCommunityName());
                community.setIntroduce(request.getIntroduce());
                community.setSimpleIntroduce(request.getSimpleIntroduce());
                community.setRegion(findRegion(request.getRegionId()));
                if (request.getRegionDetailId() != null) {
                        community.setRegionDetail(findRegionDetail(request.getRegionDetailId()));
                }
                if (request.getImageUrl() != null && !request.getImageUrl().isBlank()) {
                        community.setImgURL(request.getImageUrl().trim());
                }
                community.setImageCrop(request.getImageCrop());
                community.setCreator(findUser(request.getUserId()));
                communityRepository.save(community);
                addCreatorAsAdminMember(community);
                return communityMapper.toResponse(community);
        }

        // 커뮤니티 수정
        public CommunityDTO updateCommunity(Integer communityId, CommunityCreateDTO request) {
                Community community = findActiveCommunity(communityId);
                community.setCommunityName(request.getCommunityName());
                community.setIntroduce(request.getIntroduce());
                community.setSimpleIntroduce(request.getSimpleIntroduce());
                community.setRegion(findRegion(request.getRegionId()));
                if (request.getRegionDetailId() != null) {
                        community.setRegionDetail(findRegionDetail(request.getRegionDetailId()));
                } else {
                        community.setRegionDetail(null);
                }
                if (request.getImageUrl() != null) {
                        String trimmed = request.getImageUrl().trim();
                        community.setImgURL(trimmed.isEmpty() ? null : trimmed);
                }
                community.setImageCrop(request.getImageCrop());
                communityRepository.save(community);
                return communityMapper.toResponse(community);
        }

        // 커뮤니티 삭제
        public void deleteCommunity(Integer communityId) {
                Community community = findActiveCommunity(communityId);
                community.setDeletedAt(DateTimeConverter.now());
                communityRepository.save(community);
        }

        // 커뮤니티 단건 조회
        public CommunityDetailDTO getCommunity(Integer userId, Integer communityId) {
                return communityQueryRepository
            .getCommunity(userId, communityId);
        }

 

        // 커뮤니티 좋아요 토글

        public void toggleLike(Integer communityId, Integer userId) {
                Optional<CommunityLike> like = communityLikeRepository.findByCommunity_IdAndUser_Id(communityId,
                                userId);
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

       

        // 커뮤니티 좋아요 수 조회
        public Long getLikeCount(Integer communityId) {
                return communityRepository.countByCommunityId(communityId);
        }

        // 유저별 커뮤니티 조회(내가 가입한 커뮤니티)
        public Page<CommunityDTO> getCommunitiesByUser(Integer userId, int page, int size) {
                PageRequest pageRequest = pageRequest(page, size);
                return communityMemberRepository.findByUserId(userId, pageRequest)
                                .map(communityMember -> communityMapper.toResponse(communityMember.getCommunity()));
        }

        // 유저가 좋아요한 커뮤니티 목록
        public Page<CommunityDTO> getLikedCommunitiesByUser(Integer userId, int page, int size) {
                PageRequest pageRequest = pageRequest(page, size);
                return communityLikeRepository
                                .findByUser_IdAndCommunity_DeletedAtIsNullOrderByCreatedAtDesc(userId, pageRequest)
                                .map(communityLike -> {
                                        CommunityDTO dto = communityMapper.toResponse(communityLike.getCommunity());
                                        dto.setLiked(true);
                                        return dto;
                                });
        }

        // 커뮤니티 검색
        public Page<CommunityDTO> searchCommunities(Integer userId, Integer regionId, Integer regionDetailId,
                        String keyword, SortTypeEnum sortType, int page, int size) {
                PageRequest pageRequest = pageRequest(page, size);
                return communityQueryRepository
                                .searchCommunities(userId, regionId, regionDetailId, keyword, sortType, pageRequest)
                                .map(result -> {
                                        Integer communityId = result.getId();
                                        CommunityDTO dto = communityRepository.findById(communityId)
                                                        .map(communityMapper::toResponse)
                                                        .orElseThrow(() -> new IllegalArgumentException(
                                                                        "유효하지 않은 communityId입니다."));
                                        dto.setLikeCount(result.getLikeCount());
                                        dto.setMemberCount(result.getMemberCount());
                                        dto.setLiked(Boolean.TRUE.equals(result.getLiked()));
                                        return dto;
                                });
        }
}
