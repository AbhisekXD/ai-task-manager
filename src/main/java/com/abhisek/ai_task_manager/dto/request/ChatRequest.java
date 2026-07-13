package com.abhisek.ai_task_manager.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {
    @NotBlank(message = "Conversation ID is required")
    private String conversationId;

    @NotBlank(message = "Message cannot be empty")
    private String message;
}