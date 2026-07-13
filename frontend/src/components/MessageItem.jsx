import { useEffect, useState } from 'react'
import { Pencil, Check, X } from 'lucide-react'
import { renderMarkdown, copyToClipboard } from '../utils/markdown'

export default function MessageItem({
  message,
  isUser,
  isEditing,
  onStartEdit,
  onCancelEdit,
  onSaveEdit,
  editDisabled,
}) {
  const [editValue, setEditValue] = useState(message.content)

  useEffect(() => {
    if (isEditing) setEditValue(message.content)
  }, [isEditing, message.content])

  const handleSave = () => {
    if (editValue.trim()) {
      onSaveEdit(editValue)
    }
  }

  const handleEditKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      handleSave()
    } else if (e.key === 'Escape') {
      onCancelEdit()
    }
  }

  useEffect(() => {
    const handleCopyClick = (e) => {
      if (e.target.classList.contains('copy-btn')) {
        const code = decodeURIComponent(e.target.dataset.code)
        copyToClipboard(code)
        e.target.textContent = 'Copied!'
        setTimeout(() => {
          e.target.textContent = 'Copy'
        }, 2000)
      }
    }

    document.addEventListener('click', handleCopyClick)
    return () => document.removeEventListener('click', handleCopyClick)
  }, [])

  return (
    <div
      className={`group flex items-start gap-1 ${
        isUser ? 'justify-end' : 'justify-start'
      } mb-4`}
    >
      {isUser && !isEditing && !editDisabled && (
        <button
          onClick={onStartEdit}
          className="mt-2 opacity-0 group-hover:opacity-100 text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 transition-opacity"
          title="Edit message"
        >
          <Pencil size={14} />
        </button>
      )}
      <div
        className={`max-w-xs lg:max-w-md px-4 py-2 rounded-lg ${
          isUser
            ? 'bg-blue-600 text-white rounded-br-none'
            : 'bg-gray-200 dark:bg-gray-800 text-gray-900 dark:text-gray-100 rounded-bl-none'
        }`}
      >
        {isEditing ? (
          <div className="flex flex-col gap-2 min-w-[200px]">
            <textarea
              value={editValue}
              onChange={(e) => setEditValue(e.target.value)}
              onKeyDown={handleEditKeyDown}
              className="w-full text-sm bg-blue-700 text-white placeholder-blue-200 rounded p-2 resize-none focus:outline-none"
              rows={Math.min(6, editValue.split('\n').length + 1)}
              autoFocus
            />
            <div className="flex gap-2 justify-end">
              <button
                onClick={onCancelEdit}
                className="p-1 rounded hover:bg-blue-800"
                title="Cancel (Esc)"
              >
                <X size={14} />
              </button>
              <button
                onClick={handleSave}
                className="p-1 rounded hover:bg-blue-800"
                title="Save & regenerate (Enter)"
              >
                <Check size={14} />
              </button>
            </div>
          </div>
        ) : isUser ? (
          <p className="text-sm break-words whitespace-pre-wrap">
            {message.content}
          </p>
        ) : (
          <div
            className="max-w-none break-words text-sm leading-relaxed"
            dangerouslySetInnerHTML={{
              __html: renderMarkdown(message.content),
            }}
          />
        )}
      </div>
    </div>
  )
}
