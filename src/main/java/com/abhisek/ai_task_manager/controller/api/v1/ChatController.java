package com.abhisek.ai_task_manager.controller.api.v1;

import com.abhisek.ai_task_manager.dto.request.ChatRequest;
import com.abhisek.ai_task_manager.dto.response.ChatChunk;
import com.abhisek.ai_task_manager.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /**
     * Streams the AI response as NDJSON (one {"content":"..."} object per line).
     * JSON encoding preserves the exact token text — spaces and newlines included —
     * so the live view matches what is persisted and shown after a reload.
     */
    @PostMapping(
            value = "/stream",
            produces = MediaType.APPLICATION_NDJSON_VALUE
    )
    public Flux<ChatChunk> stream(
            @RequestBody @Valid ChatRequest request
    ) {
        log.debug("Received chat request for conversation: {}", request.getConversationId());

        return chatService.streamChat(
                request.getConversationId(),
                request.getMessage()
        ).map(ChatChunk::new);
    }
}
