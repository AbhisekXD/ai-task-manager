# Project Memory & Documentation

This document and others track the AI Task Manager project state.

## Quick Links

- **[TODO.md](./TODO.md)** — Current sprint tasks (Phase 3 polish + Phase 4 kickoff)
- **[ROADMAP.md](./ROADMAP.md)** — Complete 13-phase development roadmap
- **[ARCHITECTURE.md](./ARCHITECTURE.md)** — Backend architecture & design decisions
- **[HELP.md](./HELP.md)** — Spring Boot help & setup info

## Current Status

**Phase 3 — Better Chat Experience** (90% complete)
- Frontend: sidebar, dark mode, conversation management ✅
- Backend: conversation CRUD, chat history ✅
- Remaining: timestamps, message counts, mobile responsive, settings

**Next:** Start Phase 4 (Task Entity CRUD) when Phase 3 UI polish is done

## Tech Stack
```
Java 21 + Spring Boot 3.5.x
Spring AI 1.1.8 + Ollama (local LLM)
PostgreSQL + Spring Data JPA
HTML/CSS/JavaScript (vanilla frontend)
```

## Key Implemented Features
- ✅ AI chat with Ollama (SSE streaming)
- ✅ Conversation memory (JDBC)
- ✅ Markdown rendering + code highlighting
- ✅ Dark mode + localStorage persistence
- ✅ Sidebar with conversation list

## Architecture Overview

```
frontend/
├── index.html       (main UI)
├── css/style.css    (styling + dark mode)
└── js/chat.js       (chat logic + sidebar)

src/main/java/com/abhisek/ai_task_manager/
├── config/
│   └── AiConfig.java              (Spring AI + Ollama setup)
├── controller/
│   ├── ChatController.java         (chat endpoint, SSE)
│   ├── ChatHistoryController.java  (history endpoint)
│   └── ConversationController.java (CRUD endpoints)
├── service/
│   ├── ChatService.java
│   ├── ChatHistoryService.java
│   └── ConversationService.java
├── entity/
│   └── Conversation.java           (JPA entity)
├── repository/
│   └── ConversationRepository.java
├── dto/
│   ├── request/  (ChatRequest, CreateConversationRequest, etc.)
│   └── response/ (ApiResponse, ChatMessageResponse, etc.)
├── exception/
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
└── AiTaskManagerApplication.java
```

## Database

**Tables:**
- `conversation` — User conversations (Spring Data JPA)
- `spring_ai_chat_memory` — Chat messages (Spring AI managed)

**Setup:**
```sql
CREATE TABLE conversation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

## API Routes

### Chat
```
POST   /api/v1/chat
       Body: { "conversationId": "...", "message": "..." }
       Response: Server-Sent Events (streaming tokens)
```

### Conversation Management
```
POST   /api/v1/conversations
       Body: { "title": "New Chat" }
       Response: { "data": { "id": "...", "title": "...", ... } }

GET    /api/v1/conversations
       Response: { "data": [ { "id": "...", "title": "...", ... }, ... ] }

GET    /api/v1/conversations/{id}
       Response: { "data": { "id": "...", "title": "...", ... } }

PUT    /api/v1/conversations/{id}
       Body: { "title": "Renamed" }
       Response: { "data": { ... } }

DELETE /api/v1/conversations/{id}
       Response: { "message": "Conversation deleted" }
```

### Chat History
```
GET    /api/v1/chat/history/{conversationId}
       Response: { "data": [ { "role": "user", "content": "...", ... }, ... ] }
```

## Next Development Steps

1. **Phase 3 Polish** (1-2 hours)
   - Add timestamps to conversations
   - Show message count
   - Mobile responsive CSS
   - Search conversations feature

2. **Phase 4 Start** (4-6 hours)
   - Create Task entity
   - Build TaskRepository + TaskService
   - Create TaskController with CRUD
   - Write tests

3. **Phase 5 Preview** (2-3 hours)
   - Add Spring AI tool calling
   - Implement @Tool methods for task operations
   - Enable AI to execute backend methods

## Notes

- Local Ollama required (`ollama serve`)
- Frontend uses vanilla JS (learning purposes)
- API responses wrapped in `ApiResponse<T>` for consistency
- Chat streaming uses Server-Sent Events (SSE)
