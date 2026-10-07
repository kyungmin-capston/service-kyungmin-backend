package com.kyungmin.backend.service_kyungmin_backend.domain.chat.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.chat.entity.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {
    // 유저 한명의 채팅 메시지 전체 조회
    List<ChatMessage> findBySessionIdOrderByIdAsc(Integer sessionId);
    // LLM history용: 최근 N개를 역순으로 가져와서 서비스에서 뒤집음
    List<ChatMessage> findTop12BySessionIdOrderByIdDesc(Integer sessionId);
}
