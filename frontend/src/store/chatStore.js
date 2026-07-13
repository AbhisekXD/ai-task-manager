import { create } from 'zustand'

export const useChatStore = create((set) => ({
  currentConversationId: null,
  messages: [],
  isLoading: false,
  error: null,

  setCurrentConversation: (conversationId) =>
    set({ currentConversationId: conversationId, messages: [] }),

  addMessage: (message) =>
    set((state) => ({
      messages: [...state.messages, message],
    })),

  setMessages: (messages) =>
    set({ messages }),

  clearMessages: () =>
    set({ messages: [] }),

  setLoading: (isLoading) =>
    set({ isLoading }),

  setError: (error) =>
    set({ error }),

  streamMessage: (chunk) =>
    set((state) => {
      const messages = [...state.messages]
      const lastMessage = messages[messages.length - 1]

      if (lastMessage && lastMessage.role === 'assistant') {
        lastMessage.content += chunk
      } else {
        messages.push({
          role: 'assistant',
          content: chunk,
          createdAt: new Date().toISOString(),
        })
      }

      return { messages }
    }),

  finalizeMessage: () =>
    set((state) => {
      const messages = [...state.messages]
      const lastMessage = messages[messages.length - 1]

      if (lastMessage && lastMessage.role === 'assistant') {
        // Clean up formatting
        let content = lastMessage.content

        // Fix spacing around punctuation
        content = content.replace(/\s+([,.!?;:])/g, '$1')
        content = content.replace(/([.!?])\s+/g, '$1 ')

        // Fix multiple spaces
        content = content.replace(/\s+/g, ' ')

        // Fix common word breaks
        content = content.replace(/(\w+)\s+([_\-])([a-z])/g, '$1$2$3')

        // Trim
        content = content.trim()

        lastMessage.content = content
      }

      return { messages }
    }),
}))
