import { useThemeStore } from '../store/themeStore'
import { useConversationStore } from '../store/conversationStore'
import { useChatStore } from '../store/chatStore'
import { Sun, Moon, Menu } from 'lucide-react'

export default function Header() {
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
          {currentConversation?.title || 'AI Task Manager'}
        </h1>
      </div>

      <button
        onClick={toggleTheme}
        className="p-2 hover:bg-gray-100 dark:hover:bg-gray-800 rounded transition-colors"
        title={isDark ? 'Light mode' : 'Dark mode'}
      >
        {isDark ? <Sun size={20} /> : <Moon size={20} />}
      </button>
    </header>
  )
}
