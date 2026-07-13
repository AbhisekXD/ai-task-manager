# AI Task Manager - Architecture & Design

## Chat Storage Architecture

### Current System (Day 1-2)

We use a **hybrid approach** with two storage mechanisms:

```
User Message
    ↓
┌─────────────────────────────────────┐
│  Spring AI ChatMemory (In-Memory)   │
│  ├── Used for: LLM context window   │
│  ├── Stores: Last 30 messages       │
│  └── Scope: Current session only    │
└─────────────────────────────────────┘
    ↓
┌─────────────────────────────────────┐
│  ChatMessage Entity (Database)      │
│  ├── Used for: Persistence          │
│  ├── Stores: All messages forever   │
│  └── Scope: Permanent storage       │
└─────────────────────────────────────┘
    ↓
Database (PostgreSQL)
```

---

## Why ChatMessage Entity?

### Problem Without It (Old Approach)
```
Without ChatMessage Entity:
├── Messages only in Spring AI's in-memory ChatMemory
├── Lost on application restart ❌
├── Can't show chat history after refresh ❌
├── No way to retrieve past conversations ❌
└── No pagination or filtering of messages ❌
```

### Solution With ChatMessage Entity
```
With ChatMessage Entity:
├── Messages persist to database ✅
├── Survive application restarts ✅
├── Can load history on page refresh ✅
├── Can retrieve old conversations ✅
├── Can paginate and filter messages ✅
├── Can implement search across messages ✅
└── Enables future RAG features ✅
```

---

## ChatMessage Entity Fields

```java
@Entity
@Table(name = "chat_message")
public class ChatMessage {
    UUID id;                      // Unique message ID
    UUID conversationId;          // Which conversation
    String role;                  // "user" or "assistant"
    String content;               // The message text
    LocalDateTime createdAt;      // When sent
    String metadata;              // JSON for future extensions
}
```

---

## Data Flow

### Sending a Message
```
Frontend Input
    ↓
ChatInput.jsx sends to /api/v1/chat/stream
    ↓
ChatServiceImpl.streamChat()
    ├── Adds to Spring AI ChatMemory (context for LLM)
    ├── Sends to Ollama LLM
    └── Streams response back via SSE
    ↓
Backend persists both user + assistant messages via ChatMemory
    ↓
Spring AI auto-saves to SPRING_AI_CHAT_MEMORY table
    ↓
Frontend receives streamed response in real-time
```

### Viewing Chat History (On Refresh)
```
Page Reload
    ↓
App loads last conversationId from localStorage
    ↓
ChatContainer fetches history via GET /api/v1/chat/history/{id}
    ↓
ChatHistoryServiceImpl queries ChatMessage repository
    ↓
Returns all messages from database
    ↓
Frontend displays messages
```

---

## Three Tables in Database

### 1. `conversations`
```sql
CREATE TABLE conversations (
    id UUID PRIMARY KEY,
    title VARCHAR(150),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```
Purpose: Track conversation metadata

---

### 2. `spring_ai_chat_memory` (Auto-created by Spring AI)
```sql
CREATE TABLE spring_ai_chat_memory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conversation_id VARCHAR(255),
    message_type VARCHAR(20),        -- "USER", "ASSISTANT"
    content LONGTEXT,
    ...
);
```
Purpose: Spring AI maintains chat context for LLM memory window

---

### 3. `chat_message` (Our new table)
```sql
CREATE TABLE chat_message (
    id UUID PRIMARY KEY,
    conversation_id UUID,
    role VARCHAR(50),               -- "user", "assistant"
    content TEXT,
    created_at TIMESTAMP,
    metadata TEXT
);
```
Purpose: Persistent storage of all messages for UI display

---

## Why Two Storage Systems?

### Spring AI ChatMemory (In-Memory)
- **Purpose**: Context for the LLM (Ollama)
- **Time Window**: Only keeps last 30 messages
- **Scope**: For LLM context, not user display
- **Lost On**: Application restart

### ChatMessage Entity (Database)
- **Purpose**: User-facing chat history
- **Time Window**: All messages forever
- **Scope**: For UI and future features
- **Persistent**: Survives restarts

---

## Evolution Path (Future Phases)

### Phase 4: Task Manager
```
ChatMessage stores conversation context
    ↓
Frontend shows tasks mentioned in chat
    ↓
Users can reference tasks in conversations
```

### Phase 5: AI Tool Calling
```
AI reads messages from ChatMessage
    ↓
AI extracts task intent
    ↓
AI calls createTask() tool
    ↓
Tool result stored back in ChatMessage
```

### Phase 8: RAG (Retrieval Augmented Generation)
```
ChatMessage gets indexed into vector DB
    ↓
User uploads documents
    ↓
Embeddings created from documents
    ↓
When user asks question:
    ├── Search ChatMessage history
    ├── Search document embeddings
    └── Combine results → LLM
```

---

## Frontend State Management (Zustand)

### Chat Store
```javascript
{
  currentConversationId: "uuid-123",
  messages: [
    { role: "user", content: "...", createdAt: "..." },
    { role: "assistant", content: "...", createdAt: "..." }
  ],
  isLoading: false,
  error: null
}
```

### Conversation Store
```javascript
{
  conversations: [
    { id: "uuid-1", title: "Chat 1", createdAt: "...", updatedAt: "..." },
    { id: "uuid-2", title: "Chat 2", createdAt: "...", updatedAt: "..." }
  ],
  isLoading: false,
  error: null
}
```

### Theme Store
```javascript
{
  isDark: true,
  toggleTheme: () => {...}
}
```

---

## API Endpoints

### Chat Management
```
POST /api/v1/chat/stream
  Body: { conversationId, message }
  Response: Server-Sent Events (streaming tokens)

GET /api/v1/chat/history/{conversationId}
  Response: Array of ChatMessageResponse
  [
    { id, conversationId, role, content, createdAt },
    ...
  ]
```

### Conversation Management
```
POST /api/v1/conversations
  Body: { title? }
  Response: ConversationResponse

GET /api/v1/conversations
  Response: Array[ConversationResponse]

PUT /api/v1/conversations/{id}
  Body: { title }
  Response: ConversationResponse

DELETE /api/v1/conversations/{id}
  Response: 204 NO CONTENT
```

---

## Error Handling Flow

```
User Action
    ↓
Frontend sends to API
    ↓
Controller validates input (@Valid)
    ├─ If invalid → ValidationException
    │  Response: 422 Unprocessable Entity
    └─ If valid → Service layer
        ↓
    Service validates business logic
    ├─ If invalid → ConversationException/ChatException
    │  Response: 400 Bad Request
    └─ If valid → Database operation
        ↓
    Database success → 200 OK response
```

---

## Security Considerations (Future)

Phase 6 will add:
- User authentication (JWT)
- Role-based access control
- Message encryption
- Audit logging
- Rate limiting

Currently: ⚠️ **Open for local development only**

---

## Performance Optimizations (Phase 4+)

- [ ] Add indexes on `conversation_id`, `created_at`
- [ ] Implement message pagination (load 50 at a time)
- [ ] Cache conversation list in Redis
- [ ] Add search index for full-text search
- [ ] Archive old conversations
- [ ] Implement soft deletes

---

## Summary

**ChatMessage Entity** is essential for:
1. ✅ Persisting messages across application restarts
2. ✅ Loading chat history when page refreshes
3. ✅ Building future features (search, RAG, archives)
4. ✅ Supporting audit trails and compliance
5. ✅ Enabling analytics on conversations

Without it, users would lose all messages every time they close the browser!
