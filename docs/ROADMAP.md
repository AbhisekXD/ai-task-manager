# AI Task Manager — Roadmap

## Tech Stack
- **Backend**: Java 21, Spring Boot 3.5.x, Spring AI 1.1.8, Maven
- **LLM**: Ollama (local) with Qwen/Gemma model
- **Database**: PostgreSQL, Spring Data JPA
- **Frontend**: HTML/CSS/JavaScript (vanilla)
- **Chat Memory**: Spring AI ChatMemory with JDBC

---

## ✅ Phase 1 — AI Chat Foundation (DONE)

- ✅ Spring Boot setup
- ✅ Spring AI + Ollama integration
- ✅ ChatClient configuration
- ✅ REST API with streaming (SSE)
- ✅ Markdown rendering
- ✅ Code highlighting (Highlight.js)
- ✅ Copy code buttons
- ✅ Stop generation
- ✅ Auto-growing textarea

---

## ✅ Phase 2 — Conversation Memory (DONE)

- ✅ Spring AI ChatMemory
- ✅ MessageChatMemoryAdvisor
- ✅ Multiple conversations
- ✅ JDBC persistence (SPRING_AI_CHAT_MEMORY table)

**API Endpoints:**
```
POST   /api/v1/conversations
GET    /api/v1/conversations
GET    /api/v1/conversations/{id}
PUT    /api/v1/conversations/{id}
DELETE /api/v1/conversations/{id}
POST   /api/v1/chat (with streaming)
GET    /api/v1/chat/history/{conversationId}
```

---

## 🟡 Phase 3 — Better Chat Experience (90% DONE)

### Backend ✅
- ✅ Conversation CRUD
- ✅ Chat history API
- ✅ Exception handling

### Frontend 🟡
- ✅ Sidebar with conversation list
- ✅ Create/rename/delete conversations
- ✅ Dark mode toggle
- ✅ LocalStorage persistence
- ⏳ Conversation timestamps
- ⏳ Message count display
- ⏳ Mobile responsive UI
- ⏳ Search conversations
- ⏳ Settings page

---

## 🟡 Phase 4 — Task Manager Backend

### Entity & Database
- [ ] Task entity (id, title, description, status, priority, dueDate, createdAt, updatedAt)
- [ ] Category entity (optional)
- [ ] TaskRepository
- [ ] Database migrations

### API Layer
- [ ] TaskService interface + impl
- [ ] TaskController
- [ ] DTOs (CreateTaskRequest, UpdateTaskRequest, TaskResponse)
- [ ] Mapper (Task ↔ TaskResponse)

### Features
- [ ] CRUD operations
- [ ] Pagination & filtering
- [ ] Sorting
- [ ] Search by title/description
- [ ] Status filtering (TODO, IN_PROGRESS, DONE)
- [ ] Priority filtering (HIGH, MEDIUM, LOW)
- [ ] Validation

**Example Endpoints:**
```
POST   /api/v1/tasks
GET    /api/v1/tasks?page=0&size=10&status=TODO&priority=HIGH
GET    /api/v1/tasks/{id}
PUT    /api/v1/tasks/{id}
DELETE /api/v1/tasks/{id}
GET    /api/v1/tasks/search?q=learn
```

---

## 🟡 Phase 5 — AI Tool Calling

Enable AI to execute backend operations.

### Features
- [ ] Spring AI @Tool annotations
- [ ] Function calling integration
- [ ] Tool execution (createTask, updateTask, deleteTask, getTasks)
- [ ] Tool response handling
- [ ] User confirmation before execution

**Example:**
```
User: "Create a task to learn Spring AI tomorrow"
         ↓
LLM detects tool call
         ↓
Execute createTask()
         ↓
Return result to user
```

---

## 🟡 Phase 6 — Authentication

- [ ] Spring Security config
- [ ] User entity
- [ ] JWT token generation
- [ ] Refresh token mechanism
- [ ] Role-based access (USER, ADMIN)
- [ ] Login/Register endpoints
- [ ] Secure endpoints with @PreAuthorize

**Relationships:**
```
User 1:N Conversations
User 1:N Tasks
```

---

## 🟡 Phase 7 — File Upload

- [ ] File upload endpoint
- [ ] Store: PDF, DOCX, TXT, Images
- [ ] File metadata (filename, size, type, path)
- [ ] Associate files with conversations/tasks
- [ ] File retrieval endpoint

---

## 🟡 Phase 8 — RAG (Retrieval Augmented Generation)

AI answers from your own documents.

- [ ] pgvector integration
- [ ] Document chunking
- [ ] Embedding generation
- [ ] Vector storage
- [ ] Similarity search
- [ ] Hybrid search (vector + keyword)
- [ ] Metadata filtering

**Flow:**
```
Upload Document
         ↓
Extract Text / Chunk
         ↓
Generate Embeddings
         ↓
Store in pgvector
         ↓
User Query
         ↓
Similarity Search
         ↓
LLM Answer
```

---

## 🟡 Phase 9 — AI Agents

Multi-step autonomous workflows.

- [ ] Agent orchestration
- [ ] Planning capability
- [ ] Memory/context management
- [ ] Retry logic
- [ ] Tool chaining

**Example:**
```
User: "Plan my week"
         ↓
Agent checks tasks
         ↓
Agent prioritizes
         ↓
Agent creates schedule
         ↓
Return plan with actions
```

---

## 🟡 Phase 10 — Advanced AI

- [ ] Prompt templates
- [ ] Structured output (JSON mode)
- [ ] Multiple model support
- [ ] Vision models
- [ ] OCR on documents
- [ ] Speech input/output
- [ ] Model context protocol (MCP)
- [ ] AI-based evaluation

---

## 🟡 Phase 11 — AI Coding Assistant

Claude Code-style assistant for the project.

- [ ] Codebase indexing
- [ ] Repository understanding
- [ ] File editing
- [ ] Terminal execution
- [ ] Git integration
- [ ] Refactoring suggestions
- [ ] Test generation
- [ ] Documentation generation

---

## 🟡 Phase 12 — Production Ready

### Infrastructure
- [ ] Docker & Docker Compose
- [ ] Redis cache
- [ ] Rate limiting
- [ ] Centralized logging
- [ ] Monitoring (Prometheus/Grafana)
- [ ] Health checks

### Deployment
- [ ] Nginx reverse proxy
- [ ] CI/CD pipeline (GitHub Actions)
- [ ] Environment configs

---

## 🟡 Phase 13 — Cloud Deployment

- [ ] AWS/Azure/GCP migration
- [ ] Kubernetes setup
- [ ] Helm charts
- [ ] Load balancing
- [ ] Object storage (S3/equivalent)
- [ ] Secrets management

---

## Progress Overview

```
█████████████░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░

~35% Complete (Phases 1-2 done, Phase 3 nearly done)
```

### Completed
- ✅ AI Chat (SSE streaming)
- ✅ Markdown & code highlighting
- ✅ Conversation memory
- ✅ Conversation CRUD
- ✅ Chat history
- ✅ Sidebar UI
- ✅ Dark mode

### Next Immediate Steps
1. Complete Phase 3 UI polish
2. Start Phase 4: Task Entity + CRUD
3. Phase 5: AI Tool Calling (make AI productive)

---

## Development Guidelines

- Keep frontend vanilla (no framework) for learning
- Maintain API response wrapper format
- Use SSE for streaming responses
- Write tests for service layer
- Keep code modular and loosely coupled
