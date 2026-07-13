package com.abhisek.ai_task_manager.constant;

public class ApiConstants {
    // Success messages
    public static final String CONVERSATION_CREATED = "Conversation created successfully";
    public static final String CONVERSATION_UPDATED = "Conversation updated successfully";
    public static final String CONVERSATION_DELETED = "Conversation deleted successfully";
    public static final String CONVERSATION_FETCHED = "Conversation fetched successfully";
    public static final String CONVERSATIONS_FETCHED = "Conversations fetched successfully";
    public static final String HISTORY_FETCHED = "Chat history fetched successfully";
    public static final String HISTORY_TRUNCATED = "Chat history truncated successfully";
    public static final String HEALTH_CHECK_PASSED = "Service is healthy";
    public static final String TASK_CREATED = "Task created successfully";
    public static final String TASK_UPDATED = "Task updated successfully";
    public static final String TASK_DELETED = "Task deleted successfully";
    public static final String TASK_FETCHED = "Task fetched successfully";
    public static final String TASKS_FETCHED = "Tasks fetched successfully";

    // Error messages
    public static final String CONVERSATION_NOT_FOUND = "Conversation not found";
    public static final String INVALID_CONVERSATION_ID = "Invalid conversation ID format";
    public static final String MESSAGE_CANNOT_BE_EMPTY = "Message cannot be empty";
    public static final String TITLE_CANNOT_BE_EMPTY = "Title cannot be empty";
    public static final String INVALID_KEEP_COUNT = "keepCount must be zero or greater";
    public static final String TASK_NOT_FOUND = "Task not found";
    public static final String INTERNAL_SERVER_ERROR = "Internal server error";

    private ApiConstants() {
        // Utility class
    }
}
