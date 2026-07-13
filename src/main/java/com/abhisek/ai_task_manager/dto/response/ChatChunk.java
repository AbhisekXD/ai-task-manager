package com.abhisek.ai_task_manager.dto.response;

/**
 * A single streamed token from the AI. Sent as one NDJSON line so that
 * whitespace and newlines inside the token are preserved exactly via JSON encoding.
 */
public record ChatChunk(String content) {
}
