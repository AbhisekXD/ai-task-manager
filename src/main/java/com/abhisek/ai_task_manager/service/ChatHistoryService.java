package com.abhisek.ai_task_manager.service;

import com.abhisek.ai_task_manager.dto.response.ChatMessageResponse;

import java.util.List;
import java.util.UUID;

public interface ChatHistoryService {

    List<ChatMessageResponse> getHistory(UUID conversationId);

    /**
     * Truncates conversation history to the first {@code keepCount} messages.
     * Used when editing a previous message: everything from the edited message
     * onward is dropped so the edited message can be re-sent as the new tail.
     */
    void truncate(UUID conversationId, int keepCount);

}