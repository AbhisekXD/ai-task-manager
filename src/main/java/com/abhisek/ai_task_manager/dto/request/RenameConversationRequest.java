package com.abhisek.ai_task_manager.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RenameConversationRequest {
    @NotBlank(message = "Title cannot be empty")
    private String title;
}