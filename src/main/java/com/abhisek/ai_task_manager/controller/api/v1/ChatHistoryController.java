package com.abhisek.ai_task_manager.controller.api.v1;

import com.abhisek.ai_task_manager.constant.ApiConstants;
import com.abhisek.ai_task_manager.dto.request.TruncateHistoryRequest;
import com.abhisek.ai_task_manager.dto.response.ChatMessageResponse;
import com.abhisek.ai_task_manager.service.ChatHistoryService;
import com.abhisek.ai_task_manager.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatHistoryController {

    private final ChatHistoryService chatHistoryService;

    @GetMapping("/history/{conversationId}")
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> history(
            @PathVariable UUID conversationId
    ) {
        log.debug("Fetching chat history for conversation: {}", conversationId);

        List<ChatMessageResponse> history = chatHistoryService.getHistory(conversationId);
        log.debug("Found {} messages for conversation: {}", history.size(), conversationId);

        return ResponseEntity.ok(
                ApiResponse.success(history, ApiConstants.HISTORY_FETCHED)
        );
    }

    /**
     * Drops every message from position {@code keepCount} onward. Used when the
     * user edits an earlier message: the client truncates history up to (but not
     * including) the edited message, then re-sends it as a new turn.
     */
    @PostMapping("/history/{conversationId}/truncate")
    public ResponseEntity<ApiResponse<Void>> truncate(
            @PathVariable UUID conversationId,
            @RequestBody @Valid TruncateHistoryRequest request
    ) {
        log.debug("Truncating chat history for conversation: {} to {} messages",
                conversationId, request.getKeepCount());

        chatHistoryService.truncate(conversationId, request.getKeepCount());

        return ResponseEntity.ok(
                ApiResponse.success(null, ApiConstants.HISTORY_TRUNCATED)
        );
    }
}
