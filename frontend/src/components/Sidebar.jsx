import { useState } from 'react'
import { useConversationStore } from '../store/conversationStore'
import { useChatStore } from '../store/chatStore'
import { api } from '../services/api'
import {
  Plus,
  MessageSquare,
  Trash2,
  Edit2,
  X,
} from 'lucide-react'

export default function Sidebar() {
  const conversations = useConversationStore((state) => state.conversations)
  const addConversation = useConversationStore(
    (state) => state.addConversation
  )
  const deleteConversation = useConversationStore(
    (state) => state.deleteConversation
  )
  const updateConversation = useConversationStore(
    (state) => state.updateConversation
  )
  const currentConversationId = useChatStore((state) => state.currentConversationId)
  const setCurrentConversation = useChatStore(
    (state) => state.setCurrentConversation
  )
  const setMessages = useChatStore((state) => state.setMessages)

  const [editingId, setEditingId] = useState(null)
  const [editingTitle, setEditingTitle] = useState('')
  const [loading, setLoading] = useState(false)

  const handleNewChat = async () => {
    setLoading(true)
    try {
      const conversation = await api.createConversation(null)
      addConversation(conversation)
      setCurrentConversation(conversation.id)
      setMessages([])
    } catch (error) {
      console.error('Failed to create conversation:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleDelete = async (id) => {
    if (!confirm('Delete this conversation?')) return

    try {
      await api.deleteConversation(id)
      deleteConversation(id)
      if (currentConversationId === id) {
        localStorage.removeItem('lastConversationId')
        setCurrentConversation(null)
        setMessages([])
      }
    } catch (error) {
      console.error('Failed to delete conversation:', error)
    }
  }

  const handleRename = async (id) => {
    if (!editingTitle.trim()) return

    try {
      const updated = await api.renameConversation(id, editingTitle)
      updateConversation(id, { title: updated.title })
      setEditingId(null)
    } catch (error) {
      console.error('Failed to rename conversation:', error)
    }
  }

  const handleSelectConversation = async (id) => {
    setCurrentConversation(id)
    try {
      const messages = await api.fetchChatHistory(id)
      setMessages(messages.map((m) => ({ ...m, role: m.role.toLowerCase() })))
    } catch (error) {
      console.error('Failed to load chat history:', error)
    }
  }

  return (
    <aside className="w-64 bg-gray-50 dark:bg-gray-900 border-r border-gray-200 dark:border-gray-800 flex flex-col h-screen hidden lg:flex">
      {/* New Chat Button */}
      <div className="p-4 border-b border-gray-200 dark:border-gray-800">
        <button
          onClick={handleNewChat}
          disabled={loading}
          className="w-full flex items-center justify-center gap-2 px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg transition-colors disabled:opacity-50"
        >
          <Plus size={18} />
          New Chat
        </button>
      </div>

      {/* Conversations List */}
      <div className="flex-1 overflow-y-auto">
        {conversations.length === 0 ? (
          <div className="p-4 text-center text-gray-500 dark:text-gray-400 text-sm">
            No conversations yet
          </div>
        ) : (
          <div className="p-2 space-y-1">
            {conversations.map((conv) => (
              <div
                key={conv.id}
                className={`group flex items-center gap-2 px-3 py-2 rounded-lg cursor-pointer transition-colors ${
                  currentConversationId === conv.id
                    ? 'bg-blue-100 dark:bg-blue-900'
                    : 'hover:bg-gray-200 dark:hover:bg-gray-800'
                }`}
              >
                <MessageSquare size={16} className="flex-shrink-0" />

                {editingId === conv.id ? (
                  <input
                    autoFocus
                    value={editingTitle}
                    onChange={(e) => setEditingTitle(e.target.value)}
                    onBlur={() => handleRename(conv.id)}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter') handleRename(conv.id)
                      if (e.key === 'Escape') setEditingId(null)
                    }}
                    className="flex-1 bg-transparent border-b border-gray-400 outline-none text-sm"
                  />
                ) : (
                  <div
                    onClick={() => handleSelectConversation(conv.id)}
                    className="flex-1 truncate text-sm"
                  >
                    {conv.title}
                  </div>
                )}

                <div className="hidden group-hover:flex items-center gap-1">
                  <button
                    onClick={() => {
                      setEditingId(conv.id)
                      setEditingTitle(conv.title)
                    }}
                    className="p-1 hover:bg-gray-300 dark:hover:bg-gray-700 rounded"
                  >
                    <Edit2 size={14} />
                  </button>
                  <button
                    onClick={() => handleDelete(conv.id)}
                    className="p-1 hover:bg-red-100 dark:hover:bg-red-900 text-red-600 dark:text-red-400 rounded"
                  >
                    <Trash2 size={14} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </aside>
  )
}
