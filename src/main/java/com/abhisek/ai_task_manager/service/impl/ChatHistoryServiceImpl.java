package com.abhisek.ai_task_manager.service.impl;

import com.abhisek.ai_task_manager.constant.ApiConstants;
import com.abhisek.ai_task_manager.dto.response.ChatMessageResponse;
import com.abhisek.ai_task_manager.exception.ValidationException;
import com.abhisek.ai_task_manager.service.ChatHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatHistoryServiceImpl implements ChatHistoryService {

    // Spring AI's MessageChatMemoryAdvisor already persists every turn here
    // (table: spring_ai_chat_memory), so it is the single source of truth
    // for chat history — no separate table is needed.
    private final ChatMemory chatMemory;
    private final ChatMemoryRepository chatMemoryRepository;

    @Override
    public List<ChatMessageResponse> getHistory(UUID conversationId) {
        log.debug("Fetching chat history for conversation: {}", conversationId);

        if (conversationId == null) {
            log.warn("Null conversation ID provided");
            return List.of();
        }

        List<Message> messages = chatMemory.get(conversationId.toString());

        if (messages == null || messages.isEmpty()) {
            log.debug("No messages found for conversation: {}", conversationId);
            return List.of();
        }

        return messages.stream()
                .map(message ->
                        ChatMessageResponse.builder()
                                .role(message.getMessageType().name())
                                .content(message.getText())
                                .build()
                )
                .toList();
    }

    @Override
    public void truncate(UUID conversationId, int keepCount) {
        log.debug("Truncating conversation {} to first {} messages", conversationId, keepCount);

        if (conversationId == null) {
            log.warn("Null conversation ID provided");
            throw new ValidationException(ApiConstants.INVALID_CONVERSATION_ID);
        }

        if (keepCount < 0) {
            log.warn("Invalid keepCount {} for conversation: {}", keepCount, conversationId);
            throw new ValidationException(ApiConstants.INVALID_KEEP_COUNT);
        }

        String key = conversationId.toString();
        List<Message> messages = chatMemoryRepository.findByConversationId(key);

        if (keepCount >= messages.size()) {
            return;
        }

        chatMemoryRepository.saveAll(key, messages.subList(0, keepCount));
        log.info("Truncated conversation {} from {} to {} messages", conversationId, messages.size(), keepCount);
    }
}