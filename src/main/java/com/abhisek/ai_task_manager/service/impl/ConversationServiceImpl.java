package com.abhisek.ai_task_manager.service.impl;

import com.abhisek.ai_task_manager.constant.ApiConstants;
import com.abhisek.ai_task_manager.constant.AppConstants;
import com.abhisek.ai_task_manager.domain.entity.Conversation;
import com.abhisek.ai_task_manager.domain.mapper.ConversationMapper;
import com.abhisek.ai_task_manager.domain.repository.ConversationRepository;
import com.abhisek.ai_task_manager.dto.request.CreateConversationRequest;
import com.abhisek.ai_task_manager.dto.request.RenameConversationRequest;
import com.abhisek.ai_task_manager.dto.response.ConversationResponse;
import com.abhisek.ai_task_manager.exception.ConversationException;
import com.abhisek.ai_task_manager.exception.ResourceNotFoundException;
import com.abhisek.ai_task_manager.service.ConversationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository repository;
    private final ConversationMapper mapper;
    private final ChatMemory chatMemory;

    @Override
    @Transactional
    public ConversationResponse create(CreateConversationRequest request) {
        log.debug("Creating new conversation with request: {}", request);

        String title = (request.getTitle() == null || request.getTitle().isBlank())
                ? AppConstants.DEFAULT_CONVERSATION_TITLE
                : request.getTitle();

        Conversation conversation = Conversation.builder()
                .title(title)
                .build();

        Conversation saved = repository.save(conversation);
        log.info("Conversation created with ID: {}", saved.getId());

        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConversationResponse> getAll() {
        log.debug("Fetching all conversations");

        List<Conversation> conversations = repository.findAllByOrderByUpdatedAtDesc();
        log.debug("Found {} conversations", conversations.size());

        return mapper.toDtoList(conversations);
    }

    @Override
    @Transactional(readOnly = true)
    public ConversationResponse getById(UUID id) {
        log.debug("Fetching conversation with ID: {}", id);

        if (id == null) {
            log.warn("Null conversation ID provided");
            throw new ConversationException(ApiConstants.INVALID_CONVERSATION_ID);
        }

        Conversation conversation = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Conversation not found with ID: {}", id);
                    return new ResourceNotFoundException(ApiConstants.CONVERSATION_NOT_FOUND);
                });

        return mapper.toDto(conversation);
    }

    @Override
    @Transactional
    public ConversationResponse rename(UUID id, RenameConversationRequest request) {
        log.debug("Renaming conversation with ID: {} to: {}", id, request.getTitle());

        if (id == null) {
            log.warn("Null conversation ID provided");
            throw new ConversationException(ApiConstants.INVALID_CONVERSATION_ID);
        }

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            log.warn("Invalid title provided for conversation: {}", id);
            throw new ConversationException(ApiConstants.TITLE_CANNOT_BE_EMPTY);
        }

        Conversation conversation = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Conversation not found with ID: {}", id);
                    return new ResourceNotFoundException(ApiConstants.CONVERSATION_NOT_FOUND);
                });

        conversation.setTitle(request.getTitle());
        Conversation updated = repository.save(conversation);
        log.info("Conversation {} renamed to: {}", id, request.getTitle());

        return mapper.toDto(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.debug("Deleting conversation with ID: {}", id);

        if (id == null) {
            log.warn("Null conversation ID provided");
            throw new ConversationException(ApiConstants.INVALID_CONVERSATION_ID);
        }

        if (!repository.existsById(id)) {
            log.warn("Conversation not found with ID: {}", id);
            throw new ResourceNotFoundException(ApiConstants.CONVERSATION_NOT_FOUND);
        }

        // Clear Spring AI's chat memory store — it's the sole persistence for message
        // history (spring_ai_chat_memory table), so this is what actually deletes the chat.
        chatMemory.clear(id.toString());
        repository.deleteById(id);
        log.info("Conversation {} deleted", id);
    }
}