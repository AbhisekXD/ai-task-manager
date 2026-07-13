package com.abhisek.ai_task_manager.domain.mapper;

import com.abhisek.ai_task_manager.domain.entity.Conversation;
import com.abhisek.ai_task_manager.dto.request.CreateConversationRequest;
import com.abhisek.ai_task_manager.dto.response.ConversationResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ConversationMapper implements BaseMapper<Conversation, ConversationResponse> {

    @Override
    public ConversationResponse toDto(Conversation entity) {
        if (entity == null) {
            return null;
        }
        return ConversationResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    @Override
    public Conversation toEntity(ConversationResponse dto) {
        if (dto == null) {
            return null;
        }
        return Conversation.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .createdAt(dto.getCreatedAt())
                .updatedAt(dto.getUpdatedAt())
                .build();
    }

    public Conversation toEntityFromRequest(CreateConversationRequest request) {
        if (request == null) {
            return null;
        }
        return Conversation.builder()
                .title(request.getTitle())
                .build();
    }

    @Override
    public List<ConversationResponse> toDtoList(List<Conversation> entities) {
        if (entities == null) {
            return null;
        }
        return entities.stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<Conversation> toEntityList(List<ConversationResponse> dtos) {
        if (dtos == null) {
            return null;
        }
        return dtos.stream()
                .map(this::toEntity)
                .toList();
    }
}
