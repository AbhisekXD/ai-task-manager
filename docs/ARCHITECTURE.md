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

## Evolution Path

### Phase 4: Task Manager ✅
```
ChatMessage stores conversation context
    ↓
Frontend shows tasks in dedicated Tasks view
    ↓
Users can create/edit/delete tasks
    ↓
Manual + AI-driven task management
```

### Phase 5: AI Tool Calling ⚠️ (Implemented, Unreliable)
```
ChatServiceImpl includes TaskToolService
    ↓
AI reads task tools via Spring AI
    ↓
AI extracts intent ("create task for...")
    ↓
AI calls createTask() tool
    ↓
Result returned to user
```
**Note:** Works intermittently with qwen2.5; more reliable with capable models.

### Phase 6: RAG (Retrieval Augmented Generation) 🚀
```
User uploads document
    ↓
PDF Parser extracts text
    ↓
Text chunked into segments
    ↓
Spring AI EmbeddingModel generates vectors
    ↓
Vectors stored in pgvector (PostgreSQL extension)
    ↓
User query:
    ├── Embed query vector
    ├── Similarity search in pgvector
    ├── Retrieve top-K relevant chunks
    └── Inject into chat context
        ↓
    LLM answers with document context
```

**RAG Data Flow:**
```
Document Upload
    ↓
Document Entity (filename, content, embedding)
    ↓
DocumentService.uploadDocument()
    ├── Extract text (PDF Parser)
    ├── Chunk text (512-token chunks)
    ├── Generate embeddings (EmbeddingModel)
    └── Store in documents table
    ↓
Chat Query
    ↓
ChatServiceImpl.streamChat()
    ├── Embed user query
    ├── Call DocumentRepository.findBySimilarity()
    ├── Retrieve top-3 relevant chunks
    └── Inject: "Based on your documents: [chunks]..."
    ↓
LLM response with grounded context
```

### Phase 7: Agentic AI 🚀
```
User Goal: "Plan my week"
    ↓
AgentOrchestrator.executeWorkflow()
    ├── PlanningAgent: Analyze tasks + deadlines
    ├── AnalysisAgent: Categorize by priority
    ├── ExecutionAgent: Create optimized schedule
    └── ToolAgent: Create reminder tasks
    ↓
Multi-step execution with retries
    ↓
Return: Plan + Created Tasks
```

**Agent Architecture:**
```
User Request
    ↓
AgentOrchestrator (router & state machine)
    ├── PlanningAgent
    │   ├── Goal analysis
    │   ├── Step decomposition
    │   └── Context assembly
    ├── ExecutionAgent
    │   ├── Tool calling (createTask, etc.)
    │   ├── Retry logic
    │   └── Error recovery
    ├── MemoryManager
    │   ├── Context window management
    │   ├── Intermediate result storage
    │   └── Agent communication
    └── Stream planning steps via SSE
    ↓
Final result: Plan + Actions
```

**Example Agent Workflows:**
1. "Plan my week" → Read tasks → Categorize → Schedule → Create reminders
2. "Extract tasks from document" → Retrieve doc via RAG → Parse intent → Create tasks
3. "Suggest next task" → Analyze history → Find patterns → Recommend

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

---

## RAG Architecture (Phase 6)

### Tables
```sql
CREATE TABLE documents (
    id UUID PRIMARY KEY,
    filename VARCHAR(255) NOT NULL,
    content TEXT,
    embedding vector(1536),           -- Spring AI embedding dimension
    created_at TIMESTAMP DEFAULT NOW(),
    CONSTRAINT documents_embedding_required CHECK (embedding IS NOT NULL)
);

-- Vector similarity index for fast search
CREATE INDEX documents_embedding_index 
    ON documents USING ivfflat (embedding vector_cosine_ops) 
    WITH (lists = 100);
```

### Service Layer Flow
```
1. DocumentUploadController (POST /api/v1/documents/upload)
   ├── Receive multipart file
   ├── Call DocumentService.uploadDocument()
   └── Return DocumentResponse

2. DocumentService.uploadDocument()
   ├── PDFParser.extractText(file) → String
   ├── TextChunker.chunk(text) → List<String> (512-token chunks)
   ├── For each chunk:
   │   └── EmbeddingService.generateEmbedding(chunk) → vector
   ├── Create Document entities with embeddings
   ├── Save to DocumentRepository
   └── Return created documents

3. ChatServiceImpl.streamChat() (modified for RAG)
   ├── Embed user query
   ├── Call DocumentRepository.findBySimilarity(queryEmbedding, limit=3)
   ├── Retrieve relevant document chunks
   ├── Build context: "Based on the following documents: [chunks]"
   ├── Inject context into LLM prompt
   └── Stream LLM response with grounded context
```

### Query Optimization
```
Query: "How do I configure Spring AI?"

1. Embed query → vector
2. pgvector similarity search:
   SELECT id, filename, content, 1 - (embedding <=> query_vector) AS similarity
   FROM documents
   ORDER BY similarity DESC
   LIMIT 3
3. Inject top-3 results into prompt
4. LLM answers with document context
```

---

## Agentic AI Architecture (Phase 7)

### Agent Types
```
- PlanningAgent
  Input: Goal, context
  Output: Execution plan (list of steps)
  
- ExecutionAgent
  Input: Plan steps, available tools
  Output: Executed actions, results
  
- MemoryAgent
  Input: Execution state, intermediate results
  Output: Maintained context across steps
  
- ReflectionAgent
  Input: Execution results
  Output: Success/failure analysis, retries
```

### Agent Orchestration Loop
```
Goal: "Plan my week"
    ↓
1. Planning Phase
   ├── Read all tasks from database
   ├── Embed goal into context
   ├── LLM generates: [ Step 1, Step 2, Step 3 ]
   └── Stream planning progress

2. Execution Phase
   ├── For each step:
   │   ├── Parse step (tool name, args)
   │   ├── Call tool (createTask, updateTask, etc.)
   │   ├── Store result in MemoryManager
   │   ├── If error: ExecutionAgent retries
   │   └── Stream result to user
   └── Continue to next step

3. Reflection Phase
   ├── Analyze all results
   ├── Check for failures
   ├── If needed: Replan and retry
   └── Return final result

    ↓
Result: { steps, actions, createdTasks, status }
```

### Service Classes
```
AgentOrchestrator
├── orchestrate(workflow: String, goal: String) → ExecutionResult
├── route(goal) → Agent type
└── executeWorkflow() → planning → execution → reflection

WorkflowRegistry
├── "plan_week" → PlanningAgent → ExecutionAgent
├── "extract_tasks" → RAGAgent → ExecutionAgent
└── "suggest_next" → AnalysisAgent → RecommendationAgent

MemoryManager
├── store(key, value)
├── retrieve(key)
├── getContext() → Map<String, Object>
└── clearOldContext()

AgentUtils
├── parseToolCall(text) → { toolName, args }
├── formatResult(result) → String
└── retryWithBackoff(fn, maxRetries)
```

---

## Performance Optimizations

### Phase 4+
- [ ] Add indexes on `conversation_id`, `created_at`
- [ ] Implement message pagination (load 50 at a time)
- [ ] Cache conversation list in Redis

### Phase 6 (RAG)
- [ ] pgvector IVFFLAT index for fast similarity search
- [ ] Batch embedding generation
- [ ] Cache embeddings in Redis
- [ ] Document chunking strategy optimization
- [ ] Embedding dimension tuning (1536 default)

### Phase 7 (Agents)
- [ ] Agent execution result caching
- [ ] Retry backoff optimization
- [ ] Tool execution parallel batching
- [ ] Memory manager cleanup job

---

## Summary

**Current Architecture (Phase 4):**
1. ✅ Chat with streaming SSE
2. ✅ Persistent conversation memory
3. ✅ Task management (CRUD)
4. ✅ Tool calling infrastructure (unreliable with qwen2.5)

**Next: RAG (Phase 6)**
1. 🚀 Document upload & parsing
2. 🚀 Embedding generation
3. 🚀 Vector similarity search (pgvector)
4. 🚀 Context injection into chat

**Next: Agentic AI (Phase 7)**
1. 🚀 Multi-step planning
2. 🚀 Tool calling via agents
3. 🚀 Automatic workflow execution
4. 🚀 Streaming progress to frontend
