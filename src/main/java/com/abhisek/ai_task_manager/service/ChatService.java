package com.abhisek.ai_task_manager.service;

import reactor.core.publisher.Flux;

public interface ChatService {

    Flux<String> streamChat(
            String conversationId,
            String message
    );
}