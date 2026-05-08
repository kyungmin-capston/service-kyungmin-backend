package com.kyungmin.backend.service_kyungmin_backend.domain.community.entity;

public enum CommunityMemberStatus {
    PENDING, // 가입 신청 상태
    APPROVED, // 가입 승인 상태
    REJECTED, // 가입 거절 상태
    KICKED, // 강퇴 상태
    LEFT // 자진 탈퇴 상태
}
