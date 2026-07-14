# AI Task Manager — TODO

## Current Sprint — RAG + Agentic AI Backend Focus

**Note:** Frontend is complete. All work is backend-only. No auth/JWT for now.

---

## Foundation — LLM Provider Switching (DONE)

- ✅ Added `spring-ai-starter-model-google-genai` dependency (Gemini)
- ✅ Single-property switch: `spring.ai.model.chat: ollama | google-genai`
- ✅ `LlmProviderFactory` exposes active `ChatModel` + provider name for logging
- ✅ `LlmProperties` trimmed to just chat-memory/embedding settings (unrelated to switching)
- ✅ `.env.example` documents `GOOGLE_API_KEY`
- ✅ `LLM_PROVIDER_ARCHITECTURE.md` documents the two-provider setup

**To switch to Gemini:** set `GOOGLE_API_KEY`, change `spring.ai.model.chat` to
`google-genai` in `application.yaml`, restart.

---

## Phase 6 — RAG (Retrieval Augmented Generation)

### Database & Infrastructure
- [ ] Enable pgvector extension in PostgreSQL
  ```sql
  CREATE EXTENSION IF NOT EXISTS vector;
  ```
- [ ] Create `documents` table with embedding column
  ```sql
  CREATE TABLE documents (
    id UUID PRIMARY KEY,
    filename VARCHAR(255),
    content TEXT,
    embedding vector(1536),
    created_at TIMESTAMP
  );
  CREATE INDEX ON documents USING ivfflat (embedding vector_cosine_ops);
  ```

### Backend Implementation
- [ ] Create Document entity
  - id (UUID)
  - filename
  - content
  - embedding (vector type)
  - createdAt
  - metadata (optional JSON)

- [ ] Create DocumentRepository
  - findByIdWithEmbedding()
  - findBySimilarity(embedding, limit)
  - deleteDocument(id)

- [ ] Create EmbeddingService
  - generateEmbedding(text) → vector
  - Uses Spring AI OllamaEmbeddingModel
  - Configurable embedding dimension (1536 default)

- [ ] Create DocumentService
  - uploadDocument(file) → extract text → chunk → embed → store
  - searchDocuments(query) → embed query → similarity search
  - deleteDocument(id)

- [ ] Create DocumentController
  ```
  POST   /api/v1/documents/upload
  GET    /api/v1/documents
  GET    /api/v1/documents/{id}
  DELETE /api/v1/documents/{id}
  POST   /api/v1/documents/search?q=query
  ```

- [ ] PDF Parsing
  - Add Apache PDFBox dependency
  - Extract text from PDF
  - Handle multi-page documents

- [ ] Text Chunking Strategy
  - Configurable chunk size (512 tokens default)
  - Overlap between chunks (50 tokens)
  - Preserve context boundaries

- [ ] RAG Integration with Chat
  - Modify ChatServiceImpl to include RAG retrieval
  - When user asks: embed query → search documents → inject context
  - Format: "Based on the following documents: ... [retrieved content]"

### Testing
- [ ] Test embedding generation
- [ ] Test similarity search
- [ ] Test PDF parsing
- [ ] Test RAG context injection in chat

---

## Phase 7 — Agentic AI

### Agent Framework
- [ ] Create Agent entity (id, type, status, createdAt)
  - Types: PLANNER, EXECUTOR, SCHEDULER, ANALYZER
  
- [ ] Create AgentOrchestrator
  - Manage agent state machine
  - Route tasks between agents
  - Handle agent communication

- [ ] Create PlanningAgent
  - Multi-step planning capability
  - Break goals into sub-tasks
  - Generate execution steps
  - Stream planning progress

- [ ] Create ExecutionAgent
  - Execute planned steps
  - Tool calling (createTask, updateTask, etc.)
  - Retry logic on failure
  - Error recovery

- [ ] Create MemoryManager
  - Maintain agent context across turns
  - Store intermediate results
  - Implement context window management

### Agent Workflows
- [ ] "Plan my week" workflow
  - Read all tasks
  - Categorize by priority/deadline
  - Create optimized schedule
  - Generate reminder tasks

- [ ] "Extract tasks from document" workflow
  - Read document via RAG
  - Identify tasks mentioned
  - Extract due dates
  - Create tasks via tool calling

- [ ] "Smart task suggestion" workflow
  - Analyze task history
  - Detect patterns
  - Suggest related tasks
  - Prioritize recommendations

### API Endpoint
```
POST /api/v1/agents/execute
Body: {
  workflowType: "plan_week" | "extract_tasks" | "suggest_tasks",
  goal: "user's goal or query",
  context: { conversationId, taskIds, documentIds }
}
Response: {
  steps: [ { action, status, result } ],
  finalResult: "...",
  createdTasks: [ Task[] ]
}
```

### Testing
- [ ] Test agent planning
- [ ] Test tool execution via agents
- [ ] Test workflow completion
- [ ] Test error handling & retries

---

## Database Schema Updates
- [x] Conversations table
- [x] spring_ai_chat_memory table
- [x] Tasks table
- [ ] Documents table (Phase 6)
- [ ] Embeddings metadata table (Phase 6, optional)
- [ ] Agent_execution table (Phase 7)

---

## Dependencies to Add
### Phase 6 (RAG)
- [ ] spring-ai-ollama-embeddings (for embedding models)
- [ ] pom-jdbc (for pgvector JDBC type)
- [ ] apache-pdfbox (for PDF parsing)

### Phase 7 (Agentic AI)
- No new dependencies needed (use Spring AI + existing tools)

---

## Architecture Notes
- RAG: Document → Chunks → Embeddings → pgvector → Search → Context Injection
- Agents: Goal → Planning → Execution → Tool Calling → Result
- Stream agent planning steps to frontend via SSE for real-time feedback
- Use Spring AI ChatClient for all LLM interactions
- Maintain transaction boundaries for consistency

---

## Known Limitations
- qwen2.5 model: Tool calling is unreliable (~50% success rate)
- Solution: Use for basic features, fallback to prompt engineering for complex tasks
- Plan: Replace with better model (Mistral, etc.) for production

---

## Notes
- Frontend complete, no UI changes needed
- All work is backend-only
- Skip authentication for now (Phase 8+)
- Focus on AI capabilities (RAG, agents, planning)
- Maintain API response wrapper format (ApiResponse<T>)
- Keep code modular for future scaling
