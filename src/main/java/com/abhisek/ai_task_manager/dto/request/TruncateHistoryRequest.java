package com.abhisek.ai_task_manager.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TruncateHistoryRequest {
    @NotNull(message = "keepCount is required")
    @Min(value = 0, message = "keepCount must be zero or greater")
    private Integer keepCount;
}
