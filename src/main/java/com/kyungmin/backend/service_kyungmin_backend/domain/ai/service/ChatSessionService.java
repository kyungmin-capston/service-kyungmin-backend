package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatMessageDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatSessionCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatSessionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.ChatSession;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.mapper.ChatMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.ChatMessageRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.ChatSessionRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

// 채팅 세션(대화방) 생성·목록·메시지 조회·삭제를 담당하는 서비스입니다.
// 메시지 전송(LLM 호출 → 저장) 흐름은 HealthChatService가 따로 담당합니다.
@Service
@RequiredArgsConstructor
// 클래스 전체에 트랜잭션 적용: 메서드가 끝날 때 변경된 엔티티가 자동으로 DB에 반영됩니다(dirty checking).
@Transactional
public class ChatSessionService {

    private final ChatSessionRepository chatSessionRepository; // 채팅 세션 조회·저장
    private final ChatMessageRepository chatMessageRepository; // 세션에 속한 메시지 조회
    private final UserRepository userRepository; // 세션 주인(유저) 확인
    private final UserPetRepository userPetRepository; // 세션에 연결할 펫 확인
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
        session.setDeletedAt(LocalDateTime.now());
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
