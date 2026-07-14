package com.abhisek.ai_task_manager.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AiConfig {

    private final LlmProviderFactory llmProviderFactory;
    private final LlmProperties llmProperties;

    /**
     * ChatClient bean: uses factory to get ChatModel dynamically.
     * Supports switching between Ollama and Gemini via spring.ai.model.chat.
     */
    @Bean
    public ChatClient chatClient() {
        String provider = llmProviderFactory.getActiveProvider();
        log.info("Initializing ChatClient with provider: {}", provider);

        ChatModel chatModel = llmProviderFactory.getChatModel();
        return ChatClient.builder(chatModel).build();
    }

    /**
     * ChatMemory bean: uses configuration from LlmProperties.
     * Maintains conversation context for LLM (last N messages).
     */
    @Bean
    public ChatMemory chatMemory(ChatMemoryRepository repository) {
        int maxMessages = llmProperties.getChatMemory().getMaxMessages();
        log.info("Initializing ChatMemory with max messages: {}", maxMessages);

        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(maxMessages)
                .build();
    }
}
