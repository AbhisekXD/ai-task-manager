package com.abhisek.ai_task_manager.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Exposes the active ChatModel bean + provider name for logging.
 * Uses ObjectProvider to gracefully handle configuration issues.
 * Spring AI's spring.ai.model.chat property selects which provider activates.
 */
@Slf4j
@Component
public class LlmProviderFactory {

    private final ChatModel chatModel;
    private final String activeProvider;

    public LlmProviderFactory(
            ObjectProvider<ChatModel> chatModelProvider,
            @Value("${spring.ai.model.chat:ollama}") String activeProvider
    ) {
        this.chatModel = chatModelProvider.getIfAvailable();
        this.activeProvider = activeProvider;

        if (this.chatModel != null) {
            log.info("ChatModel initialized for provider: {}", activeProvider);
        } else {
            log.warn("ChatModel not found for provider: {}. Verify spring.ai.model.chat is set to 'ollama' or 'google-genai'", activeProvider);
        }
    }

    public ChatModel getChatModel() {
        if (chatModel == null) {
            throw new IllegalStateException(
                "ChatModel not available. Verify:\n" +
                "1. spring.ai.model.chat is set to 'ollama' or 'google-genai' in application.yaml\n" +
                "2. The corresponding Spring AI starter is in pom.xml\n" +
                "3. The provider's config (e.g., spring.ai.ollama.base-url) is set correctly"
            );
        }
        return chatModel;
    }

    public String getActiveProvider() {
        return activeProvider;
    }
}
