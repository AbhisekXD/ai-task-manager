import { useRef, useEffect, useState } from 'react'
import { useChatStore } from '../store/chatStore'
import { useConversationStore } from '../store/conversationStore'
import { api } from '../services/api'
import MessageList from './MessageList'
import ChatInput from './ChatInput'

export default function ChatContainer() {
  const currentConversationId = useChatStore(
    (state) => state.currentConversationId
  )
  const messages = useChatStore((state) => state.messages)
  const isLoading = useChatStore((state) => state.isLoading)
  const setLoading = useChatStore((state) => state.setLoading)
  const setMessages = useChatStore((state) => state.setMessages)
  const addMessage = useChatStore((state) => state.addMessage)
  const streamMessage = useChatStore((state) => state.streamMessage)
  const setError = useChatStore((state) => state.setError)
  const setCurrentConversation = useChatStore(
    (state) => state.setCurrentConversation
  )

  const messagesEndRef = useRef(null)
  const [isSending, setIsSending] = useState(false)
  const [isPaused, setIsPaused] = useState(false)
  const [editingIndex, setEditingIndex] = useState(null)
  const streamHandleRef = useRef(null)

  // Load last conversation on mount
  useEffect(() => {
    const lastConvId = localStorage.getItem('lastConversationId')
    if (lastConvId && !currentConversationId) {
      setCurrentConversation(lastConvId)
    }
  }, [setCurrentConversation, currentConversationId])

  // Load chat history when conversation changes
  useEffect(() => {
    if (currentConversationId) {
      localStorage.setItem('lastConversationId', currentConversationId)
      setLoading(true)
      api
        .fetchChatHistory(currentConversationId)
        .then((chatHistory) => {
          setMessages(
            chatHistory.map((m) => ({
              ...m,
              role: m.role.toLowerCase(),
            }))
          )
          setError(null)
        })
        .catch((error) => {
          console.error('Failed to load chat history:', error)
          setError(error.message)
        })
        .finally(() => setLoading(false))
    }
  }, [currentConversationId, setLoading, setMessages, setError])

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const handleSendMessage = async (text) => {
    if (!currentConversationId || !text.trim()) return

    setIsSending(true)
    setIsPaused(false)
    setError(null)

    try {
      // Add user message
      addMessage({
        role: 'user',
        content: text,
        createdAt: new Date().toISOString(),
      })

      // Stream AI response
      const handle = api.streamChat(currentConversationId, text, {
        onChunk: (chunk) => streamMessage(chunk),
        onError: (error) => {
          setError(error)
          console.error('Chat error:', error)
        },
      })
      streamHandleRef.current = handle
      await handle.promise
      // No post-processing needed: NDJSON preserves exact token text,
      // so the live stream already matches what is persisted.
    } catch (error) {
      setError(error.message)
      console.error('Failed to send message:', error)
    } finally {
      setIsSending(false)
      setIsPaused(false)
      streamHandleRef.current = null
    }
  }

  const handleStop = () => {
    streamHandleRef.current?.abort()
    setIsSending(false)
    setIsPaused(false)
  }

  const handlePause = () => {
    streamHandleRef.current?.pause()
    setIsPaused(true)
  }

  const handleResume = () => {
    streamHandleRef.current?.resume()
    setIsPaused(false)
  }

  const handleStartEdit = (index) => {
    setEditingIndex(index)
  }

  const handleCancelEdit = () => {
    setEditingIndex(null)
  }

  const handleEditMessage = async (index, newContent) => {
    if (!currentConversationId || !newContent.trim()) return

    try {
      // Drop the edited message and everything after it, both on the server
      // (spring_ai_chat_memory) and locally, then re-send it as a fresh turn.
      await api.truncateHistory(currentConversationId, index)
      setMessages(messages.slice(0, index))
      setEditingIndex(null)
      await handleSendMessage(newContent)
    } catch (error) {
      setError(error.message)
      console.error('Failed to edit message:', error)
    }
  }

  if (!currentConversationId) {
    return (
      <div className="flex-1 flex items-center justify-center bg-gray-50 dark:bg-gray-900">
        <div className="text-center">
          <h2 className="text-xl font-semibold mb-2">No conversation selected</h2>
          <p className="text-gray-600 dark:text-gray-400">
            Create a new chat or select one from the sidebar to get started
          </p>
        </div>
      </div>
    )
  }

  return (
    <div className="flex-1 flex flex-col bg-white dark:bg-gray-900 overflow-hidden">
      <MessageList
        messages={messages}
        ref={messagesEndRef}
        editingIndex={editingIndex}
        onStartEdit={handleStartEdit}
        onCancelEdit={handleCancelEdit}
        onEditMessage={handleEditMessage}
        disableEdit={isSending}
      />
      <ChatInput
        onSendMessage={handleSendMessage}
        onStop={handleStop}
        onPause={handlePause}
        onResume={handleResume}
        disabled={isSending || isLoading}
        isSending={isSending}
        isPaused={isPaused}
      />
    </div>
  )
}
