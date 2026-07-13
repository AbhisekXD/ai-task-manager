import { useRef, useState } from 'react'
import { Send, Square, Pause, Play } from 'lucide-react'

export default function ChatInput({
  onSendMessage,
  onStop,
  onPause,
  onResume,
  disabled,
  isSending,
  isPaused,
}) {
  const [message, setMessage] = useState('')
  const textareaRef = useRef(null)

  const handleSend = () => {
    if (message.trim()) {
      onSendMessage(message)
      setMessage('')
      if (textareaRef.current) {
        textareaRef.current.style.height = 'auto'
      }
    }
  }

  const handleKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      handleSend()
    }
  }

  const handleInput = () => {
    const textarea = textareaRef.current
    if (textarea) {
      textarea.style.height = 'auto'
      textarea.style.height = Math.min(textarea.scrollHeight, 150) + 'px'
    }
  }

  return (
    <div className="p-4 border-t border-gray-200 dark:border-gray-800 bg-white dark:bg-gray-900">
      <div className="flex gap-2">
        <textarea
          ref={textareaRef}
          value={message}
          onChange={(e) => setMessage(e.target.value)}
          onInput={handleInput}
          onKeyDown={handleKeyDown}
          placeholder="Type your message... (Shift+Enter for new line)"
          disabled={isSending || disabled}
          className="flex-1 px-4 py-2 bg-gray-100 dark:bg-gray-800 border border-gray-300 dark:border-gray-700 rounded-lg resize-none focus:outline-none focus:border-blue-500 dark:focus:border-blue-500 disabled:opacity-50"
          rows="1"
          style={{ maxHeight: '150px' }}
        />
        {isSending ? (
          <>
            <button
              onClick={isPaused ? onResume : onPause}
              className="flex-shrink-0 w-10 h-10 flex items-center justify-center bg-gray-600 hover:bg-gray-700 text-white rounded-lg transition-colors"
              title={isPaused ? 'Resume generation' : 'Pause generation'}
            >
              {isPaused ? <Play size={18} /> : <Pause size={18} />}
            </button>
            <button
              onClick={onStop}
              className="flex-shrink-0 w-10 h-10 flex items-center justify-center bg-red-600 hover:bg-red-700 text-white rounded-lg transition-colors"
              title="Stop generation (Esc)"
            >
              <Square size={18} fill="currentColor" />
            </button>
          </>
        ) : (
          <button
            onClick={handleSend}
            disabled={disabled || !message.trim()}
            className="flex-shrink-0 w-10 h-10 flex items-center justify-center bg-blue-600 hover:bg-blue-700 text-white rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
            title="Send message (Enter)"
          >
            <Send size={18} />
          </button>
        )}
      </div>
    </div>
  )
}
