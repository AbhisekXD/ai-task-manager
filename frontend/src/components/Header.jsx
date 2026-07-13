import { useThemeStore } from '../store/themeStore'
import { useConversationStore } from '../store/conversationStore'
import { useChatStore } from '../store/chatStore'
import { Sun, Moon, Menu, MessageSquare, ListChecks } from 'lucide-react'

export default function Header({ view, onViewChange }) {
  const isDark = useThemeStore((state) => state.isDark)
  const toggleTheme = useThemeStore((state) => state.toggleTheme)
  const currentConversationId = useChatStore((state) => state.currentConversationId)
  const currentConversation = useConversationStore((state) =>
    state.conversations.find((c) => c.id === currentConversationId)
  )

  return (
    <header className="flex items-center justify-between px-6 py-4 border-b border-gray-200 dark:border-gray-800 bg-white dark:bg-gray-900">
      <div className="flex items-center gap-4">
        <button className="lg:hidden p-2 hover:bg-gray-100 dark:hover:bg-gray-800 rounded">
          <Menu size={20} />
        </button>
        <h1 className="text-lg font-semibold">
          {view === 'chat'
            ? currentConversation?.title || 'AI Task Manager'
            : 'Tasks'}
        </h1>
      </div>

      <div className="flex items-center gap-2">
        <div className="flex bg-gray-100 dark:bg-gray-800 rounded-lg p-1">
          <button
            onClick={() => onViewChange('chat')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-md text-sm transition-colors ${
              view === 'chat'
                ? 'bg-white dark:bg-gray-700 shadow-sm'
                : 'text-gray-500 dark:text-gray-400'
            }`}
          >
            <MessageSquare size={15} />
            Chat
          </button>
          <button
            onClick={() => onViewChange('tasks')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-md text-sm transition-colors ${
              view === 'tasks'
                ? 'bg-white dark:bg-gray-700 shadow-sm'
                : 'text-gray-500 dark:text-gray-400'
            }`}
          >
            <ListChecks size={15} />
            Tasks
          </button>
        </div>

        <button
          onClick={toggleTheme}
          className="p-2 hover:bg-gray-100 dark:hover:bg-gray-800 rounded transition-colors"
          title={isDark ? 'Light mode' : 'Dark mode'}
        >
          {isDark ? <Sun size={20} /> : <Moon size={20} />}
        </button>
      </div>
    </header>
  )
}
