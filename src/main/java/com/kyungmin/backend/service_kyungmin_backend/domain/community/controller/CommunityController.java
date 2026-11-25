package com.kyungmin.backend.service_kyungmin_backend.domain.community.controller;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchCriteriaDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchResultDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.SortTypeEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.service.CommunityService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/communities")
@Tag(name = "Community", description = "커뮤니티 API")
public class CommunityController {

    private final CommunityService communityService;

    // 생성
    @PostMapping
    @Operation(summary = "커뮤니티 생성", description = "새 커뮤니티를 생성합니다.")
    public CommunityDTO create(@RequestBody CommunityCreateDTO request) {
        return communityService.createCommunity(request);
    }

    // 수정
    @PutMapping("/{communityId}")
    @Operation(summary = "커뮤니티 수정", description = "기존 커뮤니티를 수정합니다.")
    public CommunityDTO update(
            @Parameter(description = "커뮤니티 ID", example = "1") @PathVariable("communityId") Integer communityId,
            @RequestBody CommunityCreateDTO request) {
        return communityService.updateCommunity(communityId, request);
    }

    // 삭제 (soft delete)
    @DeleteMapping("/{communityId}")
    @Operation(summary = "커뮤니티 삭제", description = "기존 커뮤니티를 삭제합니다.")
    public void delete(
            @Parameter(description = "커뮤니티 ID", example = "1") @PathVariable("communityId") Integer communityId) {
        communityService.deleteCommunity(communityId);
    }

    // 단건 조회
    @GetMapping("/{communityId}")
    @Operation(summary = "커뮤니티 단건 조회", description = "특정 커뮤니티를 조회합니다.")
    public CommunityDetailDTO getOne(
            @Parameter(description = "커뮤니티 ID", example = "1") @PathVariable("communityId") Integer communityId,
            @Parameter(description = "유저 ID",example = "1") @RequestParam(name = "userId",required = false) Integer userId) {
        return communityService.getCommunity(userId, communityId);
    }

    // 커뮤니티 좋아요(토글)
    @PostMapping("/{communityId}/like")
    @Operation(summary = "커뮤니티 좋아요", description = "특정 커뮤니티에 좋아요를 추가합니다.")
    public void toggleCommunityLike(
            @Parameter(description = "커뮤니티 ID", example = "1") @PathVariable("communityId") Integer communityId,
            @Parameter(description = "유저 ID", example = "1") @RequestParam("userId") Integer userId) {
        communityService.toggleLike(communityId, userId);
    }

    // 커뮤니티 목록 조회
    @GetMapping("/my")
    @Operation(summary = "내 커뮤니티 목록 조회", description = "내가 가입한 커뮤니티 목록을 조회합니다.")
    public Page<CommunityDTO> getMyCommunities(
            @Parameter(description = "유저 ID", example = "1") @RequestParam("userId") Integer userId,
            @Parameter(description = "페이지 번호", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "페이지 크기", example = "10") @RequestParam(name = "size", defaultValue = "10") int size) {
        return communityService.getCommunitiesByUser(userId, page, size);
    }

    // 내가 좋아요한 커뮤니티 목록 조회
    @GetMapping("/liked")
    @Operation(summary = "내가 좋아요한 커뮤니티 목록 조회", description = "내가 좋아요한 커뮤니티 목록을 조회합니다.")
    public Page<CommunityDTO> getLikedCommunities(
            @Parameter(description = "유저 ID", example = "1") @RequestParam("userId") Integer userId,
            @Parameter(description = "페이지 번호", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "페이지 크기", example = "10") @RequestParam(name = "size", defaultValue = "10") int size) {
        return communityService.getLikedCommunitiesByUser(userId, page, size);
    }

    // 커뮤니티 검색
    @GetMapping("/search/advanced")
    @Operation(summary = "커뮤니티 검색", description = "지역, 키워드, 정렬 기준에 따라 커뮤니티를 검색합니다.")
    public Page<CommunityDTO> searchCommunities(
            @Parameter(description = "유저 ID") @RequestParam(name = "userId", required = false) Integer userId,
            @Parameter(description = "지역 ID") @RequestParam(name = "regionId", required = false) Integer regionId,
            @Parameter(description = "지역 상세 ID") @RequestParam(name = "regionDetailId", required = false) Integer regionDetailId,
            @Parameter(description = "검색 키워드") @RequestParam(name = "keyword", required = false) String keyword,
            @Parameter(description = "정렬 기준 (MOST_LIKED, LATEST, OLDEST)", example = "LATEST") @RequestParam(name = "sortType", defaultValue = "LATEST") SortTypeEnum sortType,
            @Parameter(description = "페이지 번호", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "페이지 크기", example = "10") @RequestParam(name = "size", defaultValue = "10") int size) {
        return communityService.searchCommunities(userId, regionId, regionDetailId, keyword,
                sortType, page, size);
    }
}