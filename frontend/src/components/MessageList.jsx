import { forwardRef } from 'react'
import MessageItem from './MessageItem'

const MessageList = forwardRef(
  (
    {
      messages,
      editingIndex,
      onStartEdit,
      onCancelEdit,
      onEditMessage,
      disableEdit,
    },
    ref
  ) => {
    return (
      <div className="flex-1 overflow-y-auto p-4 space-y-4">
        {messages.length === 0 ? (
          <div className="flex items-center justify-center h-full">
            <p className="text-gray-500 dark:text-gray-400">
              No messages yet. Start a conversation!
            </p>
          </div>
        ) : (
          messages.map((message, index) => (
            <MessageItem
              key={index}
              message={message}
              isUser={message.role === 'user'}
              isEditing={editingIndex === index}
              onStartEdit={() => onStartEdit(index)}
              onCancelEdit={onCancelEdit}
              onSaveEdit={(content) => onEditMessage(index, content)}
              editDisabled={disableEdit}
            />
          ))
        )}
        <div ref={ref} />
      </div>
    )
  }
)

MessageList.displayName = 'MessageList'

export default MessageList
