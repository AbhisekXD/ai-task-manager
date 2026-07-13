package com.abhisek.ai_task_manager.service;

import com.abhisek.ai_task_manager.dto.request.CreateConversationRequest;
import com.abhisek.ai_task_manager.dto.request.RenameConversationRequest;
import com.abhisek.ai_task_manager.dto.response.ConversationResponse;

import java.util.List;
import java.util.UUID;

public interface ConversationService {

    ConversationResponse create(CreateConversationRequest request);

    List<ConversationResponse> getAll();

    ConversationResponse getById(UUID id);

    ConversationResponse rename(UUID id,
                                RenameConversationRequest request);

    void delete(UUID id);

}