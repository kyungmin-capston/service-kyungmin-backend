package com.kyungmin.backend.service_kyungmin_backend.domain.community.controller;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityMemberRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityRepository;

import java.time.LocalDateTime;

import org.checkerframework.checker.units.qual.radians;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityMemberCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityMemberDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunityMember;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberRankEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberStatusEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.mapper.CommunityMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.mapper.CommunityMemberMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.service.CommunityMemberService;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.mapper.CommentMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/communities")
@RequiredArgsConstructor
@Tag(name = "CommunityMember", description = "커뮤니티 회원 관리 API")
public class CommunityMemberController {

    private final CommunityMemberService communityMemberService;
    private final CommunityMemberMapper communityMemberMapper;

    // 가입 신청
    @PostMapping("/{communityId}/members")
    @Operation(summary = "가입 신청", description = "가입 신청")
    public CommunityMemberCreateDTO joinCommunity(
            @RequestBody CommunityMemberCreateDTO dto) {
        communityMemberService.joinCommunity(dto);
        return dto;
    }

    // 승인
    @PatchMapping("/{communityId}/members/{userId}/approve")
    @Operation(summary = "가입 승인", description = "가입 승인")
    public CommunityMemberDTO approveMember(
            @PathVariable("communityId") Integer communityId,
            @PathVariable("userId") Integer userId) {

        CommunityMember member = communityMemberService.approveMember(communityId, userId);
        return communityMemberMapper.toResponse(member);
    }

    // 거절
    @PatchMapping("/{communityId}/members/{userId}/reject")
    @Operation(summary = "가입 거절", description = "가입 거절")
    public CommunityMemberDTO rejectMember(
            @PathVariable("communityId") Integer communityId,
            @PathVariable("userId") Integer userId) {

        CommunityMember member = communityMemberService.rejectMember(communityId, userId);
        return communityMemberMapper.toResponse(member);
    }

    // 강퇴
    @DeleteMapping("/{communityId}/members/{userId}/kick")
    @Operation(summary = "강제 퇴장", description = "강제 퇴장")
    public CommunityMemberDTO kickMember(
            @PathVariable("communityId") Integer communityId,
            @PathVariable("userId") Integer userId) {

        CommunityMember member = communityMemberService.kickMember(communityId, userId);
        return communityMemberMapper.toResponse(member);
    }

    // 탈퇴
    @DeleteMapping("/{communityId}/members/{userId}")
    @Operation(summary = "커뮤니티 탈퇴", description = "커뮤니티 탈퇴")
    public CommunityMemberDTO leaveCommunity(
            @Parameter(description = "커뮤니티 ID") @PathVariable("communityId") Integer communityId,
            @Parameter(description = "유저ID") @PathVariable("userId") Integer userId) {
        CommunityMember member = communityMemberService.leaveCommunity(communityId, userId);
        return communityMemberMapper.toResponse(member);
    }

    // =========================
    // 역할 변경 (OWNER / ADMIN / USER)
    // =========================
    @Operation(summary = "역할 변경", description = "(OWNER / ADMIN / USER)")
    @PatchMapping("/{communityId}/members/{userId}/rank")
    public ResponseEntity<Void> changeRank(
            @Parameter(description = "커뮤니티ID") @PathVariable("communityId") Integer communityId,
            @Parameter(description = "대상 유저ID") @PathVariable("userId") Integer userId,
            @Parameter(description = "요청자 유저ID") @RequestParam("requesterUserId") Integer requesterUserId,
            @RequestParam("rank") MemberRankEnum rank) {
        communityMemberService.changeMemberRank(
                communityId,
                requesterUserId,
                userId,
                rank);

        return ResponseEntity.ok().build();
    }

    // =========================
    // 멤버 리스트 조회 (전체 / 상태별)
    // =========================
    @Operation(summary = "멤버 리스트 조회", description = "멤버 리스트 조회 (전체 / 상태별)")
    @GetMapping("/{communityId}/members")
    public Page<CommunityMemberDTO> getMembers(
            @PathVariable("communityId") Integer communityId,
            @RequestParam(name = "status", required = false) MemberStatusEnum status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CommunityMember> members = communityMemberService.getCommunityMembers(
                communityId,
                status,
                pageable);

        Page<CommunityMemberDTO> result = members.map(communityMemberMapper::toResponse);
        return result;
    }
}