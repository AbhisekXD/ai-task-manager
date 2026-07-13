package com.abhisek.ai_task_manager.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class AiConfig {

    @Value("${app.ai.chat-memory.max-messages:30}")
    private int maxMessages;

    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        log.info("Initializing ChatClient");
        return ChatClient.create(chatModel);
    }

    @Bean
    public ChatMemory chatMemory(ChatMemoryRepository repository) {
        log.info("Initializing ChatMemory with max messages: {}", maxMessages);
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(maxMessages)
                .build();
    }
}
