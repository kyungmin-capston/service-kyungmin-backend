package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.PetContext;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatMessageDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatSessionCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatSessionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.ChatMessage;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.ChatSession;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatCategoryEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatRoleEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.guardrail.GuardMessages;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmMessage;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.mapper.ChatMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.ChatMessageRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.ChatSessionRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

// 채팅 세션(대화방)과 메시지의 DB 작업을 담당하는 서비스입니다.
// - API: 세션 생성·목록·메시지 조회·삭제
// - HealthChatService용: 펫 정보·대화 기록 조회, 질문/답변 저장
// 메시지 전송 흐름(LLM 호출)은 HealthChatService가 담당하고, DB 작업만 이 서비스를 호출합니다.
// 다른 빈(ChatSessionService)의 메서드를 거쳐야 @Transactional이 적용되므로 DB 작업을 여기에 둡니다.
@Service
@RequiredArgsConstructor
// 클래스 전체에 트랜잭션 적용: 메서드가 끝날 때 변경된 엔티티가 자동으로 DB에 반영됩니다(dirty checking).
@Transactional
public class ChatSessionService {

    private static final int HISTORY_MESSAGES = 6; // LLM에 넘길 대화 기록: 최근 3턴 (USER + ASSISTANT 쌍 3개)
    private static final int HISTORY_MAX_LENGTH = 1000; // 대화 기록 메시지 하나당 최대 글자 수 (토큰 절약)
    private static final int TITLE_LENGTH = 30; // 세션 제목은 첫 질문 앞 30자
    private static final String DISCLAIMER_SUFFIX = "\n\n" + GuardMessages.DISCLAIMER;

    private final ChatSessionRepository chatSessionRepository; // 채팅 세션 조회·저장
    private final ChatMessageRepository chatMessageRepository; // 세션에 속한 메시지 조회·저장
    private final UserRepository userRepository; // 세션 주인(유저) 확인
    private final UserPetRepository userPetRepository; // 세션에 연결할 펫 확인
    private final PetContextBuilder petContextBuilder; // 펫 프로필 → 프롬프트용 텍스트 변환
    private final ChatMapper chatMapper; // 엔티티 → 응답 DTO 변환 (MapStruct)

    // 채팅 세션 생성
    // - userId는 필수, petId는 선택(펫을 고르지 않고도 대화 가능)
    // - 생성 직후에는 title이 비어 있고, 첫 메시지를 보낼 때 채울 예정입니다.
    public ChatSessionDTO createSession(ChatSessionCreateDTO chatSessionCreateDTO) {
        // 탈퇴(삭제)하지 않은 유저인지 확인합니다.
        User user = userRepository.findByIdAndDeletedAtIsNull(chatSessionCreateDTO.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        ChatSession session = new ChatSession();
        session.setUser(user);

        // petId를 보냈을 때만 펫을 연결합니다.
        if (chatSessionCreateDTO.getPetId() != null) {
            // 삭제되지 않은 펫인지 확인합니다.
            UserPet pet = userPetRepository.findByIdAndDeletedAtIsNull(chatSessionCreateDTO.getPetId())
                    .orElseThrow(() -> new IllegalArgumentException("Pet not found"));
            // 다른 사람의 펫으로 세션을 만들면 그 펫의 프로필(몸무게·알러지)이 답변에 쓰이므로 막습니다.
            if (!pet.getUser().getId().equals(user.getId())) {
                throw new IllegalArgumentException("Pet does not belong to user");
            }
            session.setPet(pet);
        }
        // save 시 @PrePersist(onCreate)로 createdAt이 채워집니다.
        chatSessionRepository.save(session);

        return chatMapper.toSessionResponse(session);
    }

    // 내 채팅 세션 목록 조회
    // - 삭제된 세션은 제외하고, id 내림차순(최근에 만든 세션이 위)으로 반환합니다.
    // - 조회만 하므로 readOnly로 두어 불필요한 변경 감지를 생략합니다.
    @Transactional(readOnly = true)
    public List<ChatSessionDTO> getMySessions(Integer userId) {
        return chatSessionRepository.findByUserIdAndDeletedAtIsNullOrderByIdDesc(userId).stream()
                .map(chatMapper::toSessionResponse)
                .toList();
    }

    // 세션의 메시지 전체 조회
    // - 먼저 본인 세션인지 확인한 뒤(아니면 예외), 메시지를 오래된 순(id 오름차순)으로 반환합니다.
    // - 화면에서 대화 내역을 위에서 아래로 그대로 그리면 되는 순서입니다.
    @Transactional(readOnly = true)
    public List<ChatMessageDTO> getMessages(Integer sessionId, Integer userId) {
        // 반환값은 쓰지 않고, 소유권·삭제 여부 확인 용도로만 호출합니다.
        getMySession(sessionId, userId);
        return chatMessageRepository.findBySessionIdOrderByIdAsc(sessionId).stream()
                .map(chatMapper::toMessageResponse)
                .toList();
    }

    // 채팅 세션 삭제 (soft delete)
    // - 행을 지우지 않고 deletedAt에 현재 시각만 기록합니다.
    // - 이후 목록/조회 쿼리가 모두 DeletedAtIsNull 조건이라 화면에서는 사라진 것처럼 보입니다.
    // - 메시지(chat_message)는 그대로 남지만, 세션을 통해서만 조회되므로 함께 숨겨집니다.
    public void deleteSession(Integer sessionId, Integer userId) {
        ChatSession session = getMySession(sessionId, userId);
        // save를 호출하지 않아도 트랜잭션 종료 시 dirty checking으로 UPDATE가 실행됩니다.
        session.setDeletedAt(DateTimeConverter.now());
    }

    // 세션에 연결된 펫 정보를 프롬프트용 PetContext로 조회 (HealthChatService에서 사용)
    // - 본인 세션인지 먼저 확인합니다.
    // - open-in-view가 꺼져 있어 지연 로딩된 펫은 트랜잭션 안에서만 읽을 수 있으므로,
    //   여기서 값 객체(PetContext)로 바꿔서 돌려줍니다. 그래야 LLM 호출 중에도 안전하게 쓸 수 있습니다.
    @Transactional(readOnly = true)
    public PetContext getPetContext(Integer sessionId, Integer userId) {
        ChatSession session = getMySession(sessionId, userId);
        return petContextBuilder.build(session.getPet());
    }

    // 산책 리포트를 조회할 때 사용할, 본인 세션에 연결된 펫 ID를 반환합니다.
    @Transactional(readOnly = true)
    public Integer getSessionPetId(Integer sessionId, Integer userId) {
        ChatSession session = getMySession(sessionId, userId);
        return session.getPet() == null ? null : session.getPet().getId();
    }

    // LLM에 넘길 최근 대화 기록 조회 (HealthChatService에서 사용)
    // - 프론트가 보낸 기록이 아니라 DB 기록을 쓰므로, 사용자가 기록을 조작해 가드레일을 우회할 수 없습니다.
    // - 정상 답변(HEALTH) 턴만 넣고 차단·오류 턴은 뺍니다. 그래야 차단된 질문이 다음 질문에 섞여 들어가지 않습니다.
    @Transactional(readOnly = true)
    public List<LlmMessage> getHistory(Integer sessionId, Integer userId) {
        getMySession(sessionId, userId);

        // 차단된 턴을 빼고도 정상 3턴을 확보하려고 넉넉히 12개를 최신순으로 읽은 뒤, 오래된 순으로 뒤집습니다.
        List<ChatMessage> recent = new ArrayList<>(chatMessageRepository.findTop12BySessionIdOrderByIdDesc(sessionId));
        Collections.reverse(recent);

        List<LlmMessage> history = new ArrayList<>();
        ChatMessage previous = null; // 바로 앞 메시지
        for (ChatMessage message : recent) {
            // USER 질문 바로 다음의 정상(HEALTH) 답변만 한 턴으로 넣습니다.
            // 12개로 자르다 질문이 잘린 첫 답변은 앞 메시지가 없으므로 자연히 빠집니다.
            if (previous != null && previous.getRole() == ChatRoleEnum.USER
                    && message.getRole() == ChatRoleEnum.ASSISTANT
                    && message.getCategory() == ChatCategoryEnum.HEALTH) {
                history.add(LlmMessage.user(truncate(previous.getContent(), HISTORY_MAX_LENGTH)));
                history.add(LlmMessage.assistant(
                        truncate(stripDisclaimer(message.getContent()), HISTORY_MAX_LENGTH)));
            }
            previous = message;
        }
        // 가장 최근 3턴만 남깁니다.
        return history.size() <= HISTORY_MESSAGES
                ? history
                : history.subList(history.size() - HISTORY_MESSAGES, history.size());
    }

    // 질문 1개 + 답변 1개(한 턴) 저장 (HealthChatService에서 LLM 호출이 끝난 뒤 사용)
    // - draft: 가드레일/LLM이 만든 응답 (아직 저장 전이라 id·createdAt·userMessage가 비어 있음)
    // - 반환: 저장된 USER/ASSISTANT 메시지가 채워진 최종 응답
    public ChatResponseDTO saveTurn(Integer sessionId, Integer userId, String question, ChatResponseDTO draft) {
        ChatSession session = getMySession(sessionId, userId);

        ChatMessage userMessage = saveMessage(session, ChatRoleEnum.USER, question, null);
        ChatMessage assistantMessage = saveMessage(session, ChatRoleEnum.ASSISTANT,
                draft.getAssistantMessage().getContent(), draft.getAssistantMessage().getCategory());

        // 첫 질문이면 세션 제목으로 사용 (목록 화면에 표시)
        if (session.getTitle() == null) {
            session.setTitle(truncate(question.strip(), TITLE_LENGTH));
        }
        // 마지막 대화 시각 기록. save 없이도 트랜잭션 종료 시 dirty checking으로 UPDATE가 실행됩니다.
        session.setUpdatedAt(DateTimeConverter.now());

        return new ChatResponseDTO(
                chatMapper.toMessageResponse(userMessage),
                chatMapper.toMessageResponse(assistantMessage),
                draft.isBlocked(),
                draft.getUsedProfile());
    }

    // 메시지 한 건 저장. USER 메시지는 category가 null입니다.
    // IDENTITY 전략이라 save 직후 id가 채워지고, @PrePersist로 createdAt도 채워집니다.
    private ChatMessage saveMessage(ChatSession session, ChatRoleEnum role, String content,
            ChatCategoryEnum category) {
        ChatMessage message = new ChatMessage();
        message.setSession(session);
        message.setRole(role);
        message.setContent(content);
        message.setCategory(category);
        return chatMessageRepository.save(message);
    }

    // 면책 문구는 모델에 다시 보낼 필요가 없으므로 뗍니다. (토큰 절약, 모델이 문구를 따라 쓰지 않게)
    private static String stripDisclaimer(String content) {
        return content.endsWith(DISCLAIMER_SUFFIX)
                ? content.substring(0, content.length() - DISCLAIMER_SUFFIX.length())
                : content;
    }

    // 글자 수 기준 자르기. 코드 포인트 기준이라 이모지가 중간에서 깨지지 않습니다.
    private static String truncate(String text, int maxLength) {
        if (text.codePointCount(0, text.length()) <= maxLength) {
            return text;
        }
        return text.substring(0, text.offsetByCodePoints(0, maxLength));
    }

    // 본인 소유의 삭제되지 않은 세션 조회 (서비스 내부 공통 검증용)
    // - id, user_id, deleted_at IS NULL 세 조건을 모두 만족해야 세션을 돌려줍니다.
    // - 세션이 없거나 / 다른 사람 세션이거나 / 이미 삭제된 경우 모두 같은 예외를 던집니다.
    //   (다른 사람 세션이 "존재한다"는 사실도 노출하지 않기 위해 구분하지 않습니다.)
    // - getMessages, deleteSession, 그리고 이후 메시지 전송에서도 사용합니다.
    private ChatSession getMySession(Integer sessionId, Integer userId) {
        return chatSessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Chat session not found"));
    }
}
