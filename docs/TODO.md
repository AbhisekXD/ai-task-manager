# AI Task Manager — TODO

## Current Sprint — Phase 3 Completion & Phase 4 Kickoff

### Phase 3 — UI Polish (Current)
- [ ] Add conversation timestamp to sidebar
- [ ] Display message count per conversation
- [ ] Mobile responsive design (@media queries)
- [ ] Search conversations feature
- [ ] Settings page (theme, model selection, preferences)
- [ ] Better error messages (toast notifications)

### Phase 4 — Task Manager Backend (Ready to Start)
- [ ] Create Task entity (id, title, description, status, priority, dueDate, createdAt, updatedAt)
- [ ] Create Category entity (optional, for task organization)
- [ ] Create TaskRepository (Spring Data JPA)
- [ ] Create TaskService interface + TaskServiceImpl
- [ ] Create TaskController with CRUD endpoints
- [ ] Create DTOs (CreateTaskRequest, UpdateTaskRequest, TaskResponse)
- [ ] Create Mapper (Task ↔ TaskResponse)
- [ ] Implement pagination & filtering
- [ ] Add validation (NotBlank, NotNull, etc.)
- [ ] Write unit tests for Task service

#### Task API Endpoints (Phase 4)
```
POST   /api/v1/tasks              (create)
GET    /api/v1/tasks              (list with pagination/filtering)
GET    /api/v1/tasks/{id}         (get single)
PUT    /api/v1/tasks/{id}         (update)
DELETE /api/v1/tasks/{id}         (delete)
GET    /api/v1/tasks/search       (search by title/description)
```

### Phase 5 — AI Tool Calling (Future)
- [ ] Add Spring AI tool dependency
- [ ] Create @Tool methods for task operations
- [ ] Implement tool calling in ChatServiceImpl
- [ ] Handle tool responses from LLM
- [ ] Add user confirmation before tool execution
- [ ] Display tool results in chat

## Database
- [x] PostgreSQL setup
- [x] Spring Data JPA config
- [ ] Add Task table migration (Flyway or manual)
- [ ] Add Category table migration (optional)

## Testing
- [ ] Unit tests for TaskService
- [ ] Integration tests for TaskController
- [ ] API tests using Postman/curl

## Known Issues
- None currently tracked

## Dependencies to Add
For Phase 4:
- Already have: Spring Data JPA, Validation

For Phase 5:
- spring-ai-core (already included)
- No new dependencies needed

## Notes
- Keep frontend vanilla JS (no framework) for learning purposes
- Use SSE for streaming responses (already working)
- Maintain API response wrapper format (ApiResponse<T>)
