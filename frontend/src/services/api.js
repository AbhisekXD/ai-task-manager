const API_BASE = '/api/v1'

export const api = {
  // Conversation endpoints
  fetchConversations: async () => {
    const response = await fetch(`${API_BASE}/conversations`)
    if (!response.ok) throw new Error('Failed to fetch conversations')
    const data = await response.json()
    return data.data || []
  },

  createConversation: async (title) => {
    const response = await fetch(`${API_BASE}/conversations`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title }),
    })
    if (!response.ok) throw new Error('Failed to create conversation')
    const data = await response.json()
    return data.data
  },

  renameConversation: async (id, title) => {
    const response = await fetch(`${API_BASE}/conversations/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title }),
    })
    if (!response.ok) throw new Error('Failed to rename conversation')
    const data = await response.json()
    return data.data
  },

  deleteConversation: async (id) => {
    const response = await fetch(`${API_BASE}/conversations/${id}`, {
      method: 'DELETE',
    })
    if (!response.ok) throw new Error('Failed to delete conversation')
  },

  // Chat endpoints
  // Returns a handle { promise, abort, pause, resume } instead of a bare promise so the
  // caller can control an in-flight stream. Pause/resume are UI-level: the network read
  // loop keeps draining the response (so the connection never stalls/times out), but
  // chunks are queued instead of handed to onChunk until resume() flushes them.
  streamChat: (conversationId, message, { onChunk, onError }) => {
    const controller = new AbortController()
    let paused = false
    let queued = ''
    let resolveResumeWait = null

    const flush = () => {
      if (queued) {
        onChunk(queued)
        queued = ''
      }
    }

    const emit = (content) => {
      if (paused) {
        queued += content
      } else {
        onChunk(content)
      }
    }

    // Parse one NDJSON line: {"content":"..."} — JSON preserves exact spacing/newlines
    const handleLine = (line) => {
      const trimmed = line.trim()
      if (!trimmed) return
      try {
        const obj = JSON.parse(trimmed)
        if (obj.content) emit(obj.content)
      } catch (e) {
        // Ignore malformed/partial lines
      }
    }

    const run = async () => {
      try {
        const response = await fetch(`${API_BASE}/chat/stream`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            conversationId,
            message,
          }),
          signal: controller.signal,
        })

        if (!response.ok) {
          throw new Error('Failed to stream chat')
        }

        const reader = response.body.getReader()
        const decoder = new TextDecoder()
        let buffer = ''

        while (true) {
          const { done, value } = await reader.read()
          if (done) break

          buffer += decoder.decode(value, { stream: true })

          // Emit every complete line immediately for real-time rendering
          let newlineIndex
          while ((newlineIndex = buffer.indexOf('\n')) !== -1) {
            const line = buffer.slice(0, newlineIndex)
            buffer = buffer.slice(newlineIndex + 1)
            handleLine(line)
          }
        }

        // Flush any trailing content
        buffer += decoder.decode()
        if (buffer.trim()) handleLine(buffer)

        // The network side is done, but if the user paused, hold here — don't
        // reveal the queued tail until they actually resume. Without this, a
        // fast model finishes generating before the user gets to un-pause and
        // the "pause" instantly self-flushes, making it a no-op.
        if (paused) {
          await new Promise((resolve) => {
            resolveResumeWait = resolve
          })
        }
        flush()
      } catch (error) {
        flush()
        if (error.name === 'AbortError') {
          onError('Stream stopped by user')
        } else {
          onError(error.message)
        }
      }
    }

    return {
      promise: run(),
      abort: () => {
        controller.abort()
        resolveResumeWait?.()
        resolveResumeWait = null
      },
      pause: () => {
        paused = true
      },
      resume: () => {
        paused = false
        flush()
        resolveResumeWait?.()
        resolveResumeWait = null
      },
    }
  },

  // Truncates chat history to the first `keepCount` messages — used when
  // editing a previous message so it can be re-sent as a fresh turn.
  truncateHistory: async (conversationId, keepCount) => {
    const response = await fetch(
      `${API_BASE}/chat/history/${conversationId}/truncate`,
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ keepCount }),
      }
    )
    if (!response.ok) throw new Error('Failed to truncate chat history')
    const data = await response.json()
    return data.data
  },

  // Chat history endpoints
  fetchChatHistory: async (conversationId) => {
    const response = await fetch(
      `${API_BASE}/chat/history/${conversationId}`
    )
    if (!response.ok) throw new Error('Failed to fetch chat history')
    const data = await response.json()
    return data.data || []
  },

  // Health check
  healthCheck: async () => {
    const response = await fetch(`${API_BASE}/health`)
    if (!response.ok) throw new Error('Service unavailable')
    return response.json()
  },

  // Task endpoints
  fetchTasks: async ({ status, priority, search, page = 0, size = 20 } = {}) => {
    const params = new URLSearchParams({ page, size })
    if (status) params.set('status', status)
    if (priority) params.set('priority', priority)
    if (search) params.set('search', search)

    const response = await fetch(`${API_BASE}/tasks?${params.toString()}`)
    if (!response.ok) throw new Error('Failed to fetch tasks')
    const data = await response.json()
    return data.data
  },

  createTask: async (task) => {
    const response = await fetch(`${API_BASE}/tasks`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(task),
    })
    if (!response.ok) throw new Error('Failed to create task')
    const data = await response.json()
    return data.data
  },

  updateTask: async (id, task) => {
    const response = await fetch(`${API_BASE}/tasks/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(task),
    })
    if (!response.ok) throw new Error('Failed to update task')
    const data = await response.json()
    return data.data
  },

  updateTaskStatus: async (id, status) => {
    const response = await fetch(`${API_BASE}/tasks/${id}/status`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status }),
    })
    if (!response.ok) throw new Error('Failed to update task status')
    const data = await response.json()
    return data.data
  },

  deleteTask: async (id) => {
    const response = await fetch(`${API_BASE}/tasks/${id}`, {
      method: 'DELETE',
    })
    if (!response.ok) throw new Error('Failed to delete task')
  },
}
