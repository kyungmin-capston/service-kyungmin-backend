package com.kyungmin.backend.service_kyungmin_backend.domain.chat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.chat.entity.ChatSession;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Integer> {
    // 유저 한명의 채팅 세션 조회
    Optional<ChatSession> findByIdAndUserIdAndDeletedAtIsNull(Integer id, Integer userId);
    // 유저 한명의 채팅 세션 전체 조회
    List<ChatSession> findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(Integer userId);
}