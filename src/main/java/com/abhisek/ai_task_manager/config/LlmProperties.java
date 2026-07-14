package com.abhisek.ai_task_manager.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.ai")
@Getter
@Setter
public class LlmProperties {

    private ChatMemoryProperties chatMemory = new ChatMemoryProperties();

    private EmbeddingProperties embedding = new EmbeddingProperties();

    @Getter
    @Setter
    public static class ChatMemoryProperties {
        private int maxMessages = 30;
    }

    @Getter
    @Setter
    public static class EmbeddingProperties {
        private int dimension = 1536;
    }
}
