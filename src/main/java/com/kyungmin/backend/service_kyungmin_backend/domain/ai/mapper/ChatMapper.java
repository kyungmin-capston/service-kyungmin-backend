package com.kyungmin.backend.service_kyungmin_backend.domain.ai.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatMessageDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.ChatSessionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.ChatMessage;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.ChatSession;

@Mapper(componentModel = "spring")
public interface ChatMapper {

    // pet이 null(펫 미선택 대화)이면 petId도 null
    @Mapping(target = "petId", source = "pet.id")
    ChatSessionDTO toSessionResponse(ChatSession chatSession);

    ChatMessageDTO toMessageResponse(ChatMessage chatMessage);
}
