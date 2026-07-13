package com.abhisek.ai_task_manager.controller.api.v1;

import com.abhisek.ai_task_manager.constant.ApiConstants;
import com.abhisek.ai_task_manager.dto.request.CreateConversationRequest;
import com.abhisek.ai_task_manager.dto.request.RenameConversationRequest;
import com.abhisek.ai_task_manager.dto.response.ConversationResponse;
import com.abhisek.ai_task_manager.service.ConversationService;
import com.abhisek.ai_task_manager.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @PostMapping
    public ResponseEntity<ApiResponse<ConversationResponse>> create(
            @RequestBody(required = false) CreateConversationRequest request
    ) {
        log.debug("Creating new conversation");

        if (request == null) {
            request = new CreateConversationRequest(null);
        }

        ConversationResponse response = conversationService.create(request);
        log.info("Conversation created with ID: {}", response.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, ApiConstants.CONVERSATION_CREATED));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ConversationResponse>>> getAll() {
        log.debug("Fetching all conversations");

        List<ConversationResponse> response = conversationService.getAll();
        log.debug("Found {} conversations", response.size());

        return ResponseEntity.ok(
                ApiResponse.success(response, ApiConstants.CONVERSATIONS_FETCHED)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConversationResponse>> getById(
            @PathVariable UUID id
    ) {
        log.debug("Fetching conversation with ID: {}", id);

        ConversationResponse response = conversationService.getById(id);

        return ResponseEntity.ok(
                ApiResponse.success(response, ApiConstants.CONVERSATION_FETCHED)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ConversationResponse>> rename(
            @PathVariable UUID id,
            @Valid @RequestBody RenameConversationRequest request
    ) {
        log.debug("Renaming conversation with ID: {}", id);

        ConversationResponse response = conversationService.rename(id, request);
        log.info("Conversation {} renamed successfully", id);

        return ResponseEntity.ok(
                ApiResponse.success(response, ApiConstants.CONVERSATION_UPDATED)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id
    ) {
        log.debug("Deleting conversation with ID: {}", id);

        conversationService.delete(id);
        log.info("Conversation {} deleted successfully", id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success(null, ApiConstants.CONVERSATION_DELETED));
    }
}
