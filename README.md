# AI Task Manager

A Spring Boot + React AI-powered task management application with real-time chat streaming and persistent conversation history.

## Quick Start

### Backend
```bash
mvn spring-boot:run
```
Requires: Java 21, PostgreSQL, Ollama

### Frontend
```bash
cd frontend
npm install
npm run dev
```

## Documentation

All project documentation is in the `/docs` folder:

- **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)** — Backend architecture, data models, and design decisions
- **[docs/MEMORY.md](docs/MEMORY.md)** — Project status, tech stack, and key features
- **[docs/ROADMAP.md](docs/ROADMAP.md)** — Development phases and future enhancements
- **[docs/TODO.md](docs/TODO.md)** — Current sprint tasks and improvements
- **[docs/HELP.md](docs/HELP.md)** — Spring Boot setup and troubleshooting

## Tech Stack

- **Backend:** Java 21, Spring Boot 3.5.x, Spring AI 1.1.8, PostgreSQL
- **Frontend:** React, Vite, Zustand, Tailwind CSS
- **AI Model:** Ollama (qwen2.5:0.5b)

## Key Features

- 💬 Real-time AI chat with streaming responses
- 📝 Conversation management (create, rename, delete)
- 🔄 Persistent chat history via JDBC
- 🎨 Dark mode with localStorage persistence
- ⚡ NDJSON streaming for instant token display
- 🛠️ RESTful API with comprehensive error handling

## API Endpoints

### Chat
```
POST /api/v1/chat/stream
     Stream AI responses in NDJSON format

GET /api/v1/chat/history/{conversationId}
    Fetch chat history for a conversation
```

### Conversations
```
POST   /api/v1/conversations           Create new conversation
GET    /api/v1/conversations           List all conversations
GET    /api/v1/conversations/{id}      Get conversation by ID
PUT    /api/v1/conversations/{id}      Rename conversation
DELETE /api/v1/conversations/{id}      Delete conversation
```

## Database

The application uses two persistence layers:
- **conversation** — Conversation metadata (Spring Data JPA)
- **spring_ai_chat_memory** — Chat message history (Spring AI managed)

Messages are deleted when their parent conversation is deleted via cascade.

## Development

See [docs/MEMORY.md](docs/MEMORY.md) for current project status and architecture overview.
