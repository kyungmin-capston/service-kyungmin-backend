package com.kyungmin.backend.service_kyungmin_backend.domain.ai.controller;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatMessageDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatSessionCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatSessionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.service.ChatSessionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai/chat/sessions")
@Tag(name = "AiChat", description = "AI 건강 챗봇 API")
public class AiChatController {

    private final ChatSessionService chatSessionService;

    // 채팅 세션 생성
    @PostMapping
    @Operation(summary = "채팅 세션 생성", description = "새 대화 세션을 만듭니다. petId는 선택입니다.")
    public ChatSessionDTO createSession(@Validated @RequestBody ChatSessionCreateDTO dto) {
        return chatSessionService.createSession(dto);
    }

    // 내 채팅 세션 목록
    @GetMapping
    @Operation(summary = "채팅 세션 목록", description = "나의 대화 세션 목록을 최신 생성순으로 조회합니다.")
    public List<ChatSessionDTO> getMySessions(
            @Parameter(description = "유저 ID", example = "1") @RequestParam("userId") Integer userId) {
        return chatSessionService.getMySessions(userId);
    }

    // 세션 메시지 조회
    @GetMapping("/{sessionId}/messages")
    @Operation(summary = "채팅 메시지 조회", description = "세션의 메시지 전체를 오래된 순으로 조회합니다.")
    public List<ChatMessageDTO> getMessages(
            @PathVariable("sessionId") Integer sessionId,
            @Parameter(description = "유저 ID", example = "1") @RequestParam("userId") Integer userId) {
        return chatSessionService.getMessages(sessionId, userId);
    }

    // 채팅 세션 삭제 (soft delete)
    @DeleteMapping("/{sessionId}")
    @Operation(summary = "채팅 세션 삭제", description = "대화 세션을 삭제합니다.")
    public void deleteSession(
            @PathVariable("sessionId") Integer sessionId,
            @Parameter(description = "유저 ID", example = "1") @RequestParam("userId") Integer userId) {
        chatSessionService.deleteSession(sessionId, userId);
    }

    // TODO: 메시지 전송 POST /{sessionId}/messages → HealthChatService 구현 후 추가
}
