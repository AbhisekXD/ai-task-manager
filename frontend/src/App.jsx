import { useEffect, useState } from 'react'
import { useThemeStore } from './store/themeStore'
import { useConversationStore } from './store/conversationStore'
import { api } from './services/api'
import Header from './components/Header'
import Sidebar from './components/Sidebar'
import ChatContainer from './components/ChatContainer'
import TasksView from './components/TasksView'
import ErrorBoundary from './components/ErrorBoundary'

function App() {
  const [view, setView] = useState('chat')
  const initTheme = useThemeStore((state) => state.initTheme)
  const setConversations = useConversationStore(
    (state) => state.setConversations
  )
  const setConversationError = useConversationStore(
    (state) => state.setError
  )
  const setConversationLoading = useConversationStore(
    (state) => state.setLoading
  )

  useEffect(() => {
    initTheme()
  }, [initTheme])

  useEffect(() => {
    const loadConversations = async () => {
      setConversationLoading(true)
      try {
        const conversations = await api.fetchConversations()
        setConversations(conversations)
        setConversationError(null)
      } catch (error) {
        setConversationError(error.message)
        console.error('Failed to load conversations:', error)
      } finally {
        setConversationLoading(false)
      }
    }

    loadConversations()
  }, [setConversations, setConversationError, setConversationLoading])

  return (
    <ErrorBoundary>
      <div className="flex h-screen bg-white dark:bg-gray-900">
        {view === 'chat' && <Sidebar />}
        <div className="flex-1 flex flex-col">
          <Header view={view} onViewChange={setView} />
          {view === 'chat' ? <ChatContainer /> : <TasksView />}
        </div>
      </div>
    </ErrorBoundary>
  )
}

export default App
