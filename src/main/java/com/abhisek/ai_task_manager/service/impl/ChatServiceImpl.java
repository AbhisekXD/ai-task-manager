package com.abhisek.ai_task_manager.service.impl;

import com.abhisek.ai_task_manager.config.LlmProviderFactory;
import com.abhisek.ai_task_manager.constant.ApiConstants;
import com.abhisek.ai_task_manager.exception.ChatException;
import com.abhisek.ai_task_manager.exception.ValidationException;
import com.abhisek.ai_task_manager.service.ChatService;
import com.abhisek.ai_task_manager.service.TaskToolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private final TaskToolService taskToolService;
    private final LlmProviderFactory llmProviderFactory;

    // NOTE: no @Transactional here. This method returns a reactive Flux that is
    // subscribed to *after* the method returns. A servlet (imperative) transaction
    // would open and close around the method body only, and can buffer/block the
    // stream so the whole response arrives at once. Streaming must stay outside a tx.
    @Override
    public Flux<String> streamChat(
            String conversationId,
            String message
    ) {
        String provider = llmProviderFactory.getActiveProvider();
        log.debug("Starting chat stream for conversation: {} (provider: {})", conversationId, provider);

        if (message == null || message.trim().isEmpty()) {
            log.warn("Attempt to send empty message for conversation: {}", conversationId);
            throw new ValidationException(ApiConstants.MESSAGE_CANNOT_BE_EMPTY);
        }

        long start = System.currentTimeMillis();

        log.debug("Building prompt with tools for conversation: {} using {} provider", conversationId, provider);

        var promptSpec = chatClient
                .prompt()
                .tools(taskToolService)
                .advisors(
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .build()
                )
                .advisors(spec ->
                        spec.param(
                                ChatMemory.CONVERSATION_ID,
                                conversationId
                        )
                )
                .user(message);

        return promptSpec
                .stream()
                .content()
                .doOnComplete(() ->
                        log.info(
                                "Chat stream completed for conversation: {} in {} ms",
                                conversationId,
                                System.currentTimeMillis() - start
                        )
                )
                .onErrorMap(e -> {
                    log.error("Chat stream failed for conversation: {}", conversationId, e);
                    return new ChatException("Failed to stream chat response", e);
                });
    }
}