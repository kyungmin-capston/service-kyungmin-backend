package com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {

	List<ChatMessage> findBySessionIdOrderByIdAsc(Integer sessionId);

	List<ChatMessage> findTop12BySessionIdOrderByIdDesc(Integer sessionId);
}
