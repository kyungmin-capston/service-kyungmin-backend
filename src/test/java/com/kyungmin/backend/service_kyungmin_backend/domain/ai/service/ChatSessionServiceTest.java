package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.ChatMessage;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.ChatSession;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatCategoryEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatRoleEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.guardrail.GuardMessages;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmMessage;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.mapper.ChatMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.ChatMessageRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.ChatSessionRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;

// getHistory의 대화 기록 구성 규칙(정상 턴만, 최근 3턴, 면책 문구 제거)을 확인합니다.
class ChatSessionServiceTest {

    private static final int SESSION_ID = 10;
    private static final int USER_ID = 1;

    private ChatMessageRepository chatMessageRepository;
    private ChatSessionService service;

    @BeforeEach
    void setUp() {
        ChatSessionRepository chatSessionRepository = mock(ChatSessionRepository.class);
        chatMessageRepository = mock(ChatMessageRepository.class);
        service = new ChatSessionService(chatSessionRepository, chatMessageRepository,
                mock(UserRepository.class), mock(UserPetRepository.class), new PetContextBuilder(),
                mock(ChatMapper.class));
        when(chatSessionRepository.findByIdAndUserIdAndDeletedAtIsNull(SESSION_ID, USER_ID))
                .thenReturn(Optional.of(new ChatSession()));
    }

    // 오래된 순으로 받은 메시지를 리포지토리처럼 최신순(id 내림차순)으로 돌려주게 합니다.
    private void givenMessages(ChatMessage... oldestFirst) {
        List<ChatMessage> newestFirst = new ArrayList<>(List.of(oldestFirst));
        Collections.reverse(newestFirst);
        when(chatMessageRepository.findTop12BySessionIdOrderByIdDesc(SESSION_ID)).thenReturn(newestFirst);
    }

    private static ChatMessage user(String content) {
        return message(ChatRoleEnum.USER, content, null);
    }

    private static ChatMessage assistant(String content, ChatCategoryEnum category) {
        return message(ChatRoleEnum.ASSISTANT, content, category);
    }

    private static ChatMessage message(ChatRoleEnum role, String content, ChatCategoryEnum category) {
        ChatMessage message = new ChatMessage();
        message.setRole(role);
        message.setContent(content);
        message.setCategory(category);
        return message;
    }

    @Test
    void 차단_오류_턴은_빼고_정상_턴만_넣는다() {
        givenMessages(
                user("q1"), assistant("a1", ChatCategoryEnum.HEALTH),
                user("경련"), assistant(GuardMessages.EMERGENCY, ChatCategoryEnum.EMERGENCY),
                user("날씨"), assistant(GuardMessages.OFF_TOPIC, ChatCategoryEnum.OFF_TOPIC),
                user("q2"), assistant(GuardMessages.ERROR, ChatCategoryEnum.ERROR),
                user("q3"), assistant("a3", ChatCategoryEnum.HEALTH));

        assertThat(service.getHistory(SESSION_ID, USER_ID)).containsExactly(
                LlmMessage.user("q1"), LlmMessage.assistant("a1"),
                LlmMessage.user("q3"), LlmMessage.assistant("a3"));
    }

    @Test
    void 최근_3턴만_남긴다() {
        givenMessages(
                user("q1"), assistant("a1", ChatCategoryEnum.HEALTH),
                user("q2"), assistant("a2", ChatCategoryEnum.HEALTH),
                user("q3"), assistant("a3", ChatCategoryEnum.HEALTH),
                user("q4"), assistant("a4", ChatCategoryEnum.HEALTH));

        assertThat(service.getHistory(SESSION_ID, USER_ID)).containsExactly(
                LlmMessage.user("q2"), LlmMessage.assistant("a2"),
                LlmMessage.user("q3"), LlmMessage.assistant("a3"),
                LlmMessage.user("q4"), LlmMessage.assistant("a4"));
    }

    @Test
    void 질문이_잘린_첫_답변은_빼고_면책문구는_뗀다() {
        givenMessages(
                assistant("잘린 답변", ChatCategoryEnum.HEALTH),
                user("q1"), assistant("a1\n\n" + GuardMessages.DISCLAIMER, ChatCategoryEnum.HEALTH));

        assertThat(service.getHistory(SESSION_ID, USER_ID)).containsExactly(
                LlmMessage.user("q1"), LlmMessage.assistant("a1"));
    }

    @Test
    void 메시지가_없으면_빈_기록() {
        givenMessages();

        assertThat(service.getHistory(SESSION_ID, USER_ID)).isEmpty();
    }
}
