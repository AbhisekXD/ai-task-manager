package com.abhisek.ai_task_manager.exception;

public class ConversationException extends RuntimeException {
    public ConversationException(String message) {
        super(message);
    }

    public ConversationException(String message, Throwable cause) {
        super(message, cause);
    }
}
