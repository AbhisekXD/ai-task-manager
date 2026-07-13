# AI Task Manager - Frontend

React frontend for the AI Task Manager application built with Vite, Zustand, and Tailwind CSS.

## Tech Stack

- **Vite** - Next generation build tool
- **React 18** - UI library
- **JavaScript** - No TypeScript
- **Zustand** - State management
- **Tailwind CSS** - Utility-first CSS framework
- **Marked** - Markdown parser
- **Highlight.js** - Code syntax highlighting

## Project Structure

```
frontend/
├── src/
│   ├── components/         # React components
│   │   ├── Header.jsx
│   │   ├── Sidebar.jsx
│   │   ├── ChatContainer.jsx
│   │   ├── MessageList.jsx
│   │   ├── MessageItem.jsx
│   │   ├── ChatInput.jsx
│   │   └── ErrorBoundary.jsx
│   ├── store/             # Zustand state management
│   │   ├── chatStore.js
│   │   ├── conversationStore.js
│   │   └── themeStore.js
│   ├── services/          # API services
│   │   └── api.js
│   ├── utils/             # Utility functions
│   │   └── markdown.js
│   ├── App.jsx            # Root component
│   ├── main.jsx           # Entry point
│   └── index.css          # Global styles
├── index.html             # HTML template
├── vite.config.js         # Vite configuration
├── tailwind.config.js     # Tailwind configuration
├── postcss.config.js      # PostCSS configuration
└── package.json           # Dependencies
```

## Installation

```bash
cd frontend
npm install
```

## Development

```bash
npm run dev
```

The app will be available at `http://localhost:5173`

Make sure the Spring Boot backend is running on `http://localhost:8080`

## Build

```bash
npm run build
```

## Features

- ✅ Real-time chat with AI (SSE streaming)
- ✅ Markdown rendering with syntax highlighting
- ✅ Dark/Light mode toggle
- ✅ Conversation management (create, rename, delete)
- ✅ Chat history persistence
- ✅ Responsive design
- ✅ Copy code blocks
- ✅ Auto-scrolling messages

## API Integration

The frontend communicates with the backend via REST API:

- `POST /api/v1/conversations` - Create conversation
- `GET /api/v1/conversations` - List conversations
- `PUT /api/v1/conversations/{id}` - Rename conversation
- `DELETE /api/v1/conversations/{id}` - Delete conversation
- `POST /api/v1/chat/stream` - Stream chat response
- `GET /api/v1/chat/history/{id}` - Get chat history
- `GET /api/v1/health` - Health check

## State Management (Zustand)

### Chat Store
- `currentConversationId` - Active conversation ID
- `messages` - Array of messages
- `isLoading` - Loading state
- `error` - Error message
- `addMessage()` - Add single message
- `streamMessage()` - Append token to last message
- `clearMessages()` - Clear all messages

### Conversation Store
- `conversations` - Array of conversations
- `isLoading` - Loading state
- `error` - Error message
- `addConversation()` - Add new conversation
- `updateConversation()` - Update conversation
- `deleteConversation()` - Delete conversation

### Theme Store
- `isDark` - Dark mode flag
- `toggleTheme()` - Toggle dark mode
- `initTheme()` - Initialize theme from localStorage

## Environment Variables

Create a `.env` file based on `.env.example`:

```
VITE_API_URL=http://localhost:8080/api/v1
```

## Next Steps

- Add user authentication
- Add task management UI
- Add file upload support
- Implement PWA features
- Add more customization options
