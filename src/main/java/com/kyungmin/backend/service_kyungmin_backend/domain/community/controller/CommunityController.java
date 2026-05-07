package com.kyungmin.backend.service_kyungmin_backend.domain.community.controller;

import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchCriteriaDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchResultDTO;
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
            @Parameter(description = "커뮤니티 ID", example = "1")
            @PathVariable("communityId") Integer communityId,
            @RequestBody CommunityCreateDTO request) {
        return communityService.updateCommunity(communityId, request);
    }

    // 삭제 (soft delete)
    @DeleteMapping("/{communityId}")
    @Operation(summary = "커뮤니티 삭제", description = "기존 커뮤니티를 삭제합니다.")
    public void delete(@Parameter(description = "커뮤니티 ID", example = "1")
                       @PathVariable("communityId") Integer communityId) {
        communityService.deleteCommunity(communityId);
    }

    // 단건 조회
    @GetMapping("/{communityId}")
    @Operation(summary = "커뮤니티 단건 조회", description = "특정 커뮤니티를 조회합니다.")
    public CommunityDTO getOne(@Parameter(description = "커뮤니티 ID", example = "1")
                                @PathVariable("communityId") Integer communityId) {
        return communityService.getCommunity(communityId);
    }

    // 전체 조회 (페이징)
    @GetMapping
    @Operation(summary = "커뮤니티 전체 조회", description = "모든 커뮤니티를 조회합니다.")
    public CommunitySearchResultDTO getAll(
            @Parameter(description = "지역 ID", example = "1")
            @RequestParam(name = "regionId", required = false) Integer regionId,
            @Parameter(description = "지역 상세 ID", example = "1")
            @RequestParam(name = "regionDetailId", required = false) Integer regionDetailId,
            @Parameter(description = "검색어(커뮤니티명 LIKE 검색)", example = "강아지")
            @RequestParam(name = "searchValue", required = false) String searchValue,
            @Parameter(description = "조회 개수", example = "10")
            @RequestParam(name = "limit", defaultValue = "10") Integer limit,
            @Parameter(description = "조회 시작 위치", example = "0")
            @RequestParam(name = "offset", defaultValue = "0") Integer offset
    ) {
        CommunitySearchCriteriaDTO criteria = new CommunitySearchCriteriaDTO();
        criteria.setRegionId(regionId);
        criteria.setRegionDetailId(regionDetailId);
        criteria.setSearchValue(searchValue);
        criteria.setLimit(limit);
        criteria.setOffset(offset);
        return communityService.getCommunities(criteria);
    }

    // 지역 필터 조회
    @GetMapping("/search")
    @Operation(summary = "지역별 커뮤니티 조회", description = "지정된 지역의 커뮤니티를 조회합니다.")
    public CommunitySearchResultDTO getByRegion(
            @Parameter(description = "지역 ID", example = "1")
            @RequestParam(name = "regionId") Integer regionId,
            @Parameter(description = "지역 상세 ID", example = "1")
            @RequestParam(name = "regionDetailId", required = false) Integer regionDetailId,
            @Parameter(description = "검색어(커뮤니티명 LIKE 검색)", example = "강아지")
            @RequestParam(name = "searchValue", required = false) String searchValue,
            @Parameter(description = "조회 개수", example = "10")
            @RequestParam(name = "limit", defaultValue = "10") Integer limit,
            @Parameter(description = "조회 시작 위치", example = "0")
            @RequestParam(name = "offset", defaultValue = "0") Integer offset
    ) {
        CommunitySearchCriteriaDTO criteria = new CommunitySearchCriteriaDTO();
        criteria.setRegionId(regionId);
        criteria.setRegionDetailId(regionDetailId);
        criteria.setSearchValue(searchValue);
        criteria.setLimit(limit);
        criteria.setOffset(offset);
        return communityService.getCommunities(criteria);
    }
    // 커뮤니티 좋아요
    @PostMapping("/{communityId}/like")
    @Operation(summary = "커뮤니티 좋아요", description = "특정 커뮤니티에 좋아요를 추가합니다.")
    public void toggleCommunityLike(
            @Parameter(description = "커뮤니티 ID", example = "1")
            @PathVariable("communityId") Integer communityId,
            @Parameter(description = "유저 ID", example = "1")
            @RequestParam("userId") Integer userId) {
        communityService.toggleLike(communityId, userId);
    }
    
}