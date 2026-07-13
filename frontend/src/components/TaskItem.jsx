import { Pencil, Trash2 } from 'lucide-react'

const STATUS_OPTIONS = ['TODO', 'IN_PROGRESS', 'DONE']

const PRIORITY_STYLES = {
  LOW: 'bg-gray-100 text-gray-700 dark:bg-gray-800 dark:text-gray-300',
  MEDIUM: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900 dark:text-yellow-300',
  HIGH: 'bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-300',
}

export default function TaskItem({ task, onStatusChange, onEdit, onDelete }) {
  const isDone = task.status === 'DONE'

  return (
    <div className="group flex items-start gap-3 px-4 py-3 border-b border-gray-200 dark:border-gray-800 hover:bg-gray-50 dark:hover:bg-gray-800/50">
      <select
        value={task.status}
        onChange={(e) => onStatusChange(task.id, e.target.value)}
        className="mt-0.5 text-xs bg-gray-100 dark:bg-gray-800 border border-gray-300 dark:border-gray-700 rounded px-1.5 py-1 focus:outline-none"
      >
        {STATUS_OPTIONS.map((s) => (
          <option key={s} value={s}>
            {s.replace('_', ' ')}
          </option>
        ))}
      </select>

      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2">
          <p
            className={`text-sm font-medium truncate ${
              isDone ? 'line-through text-gray-400 dark:text-gray-500' : ''
            }`}
          >
            {task.title}
          </p>
          <span
            className={`shrink-0 text-xs px-2 py-0.5 rounded-full ${PRIORITY_STYLES[task.priority]}`}
          >
            {task.priority}
          </span>
        </div>
        {task.description && (
          <p className="text-sm text-gray-500 dark:text-gray-400 truncate mt-0.5">
            {task.description}
          </p>
        )}
        {task.dueDate && (
          <p className="text-xs text-gray-400 dark:text-gray-500 mt-0.5">
            Due {task.dueDate}
          </p>
        )}
      </div>

      <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
        <button
          onClick={() => onEdit(task)}
          className="p-1.5 hover:bg-gray-200 dark:hover:bg-gray-700 rounded"
          title="Edit task"
        >
          <Pencil size={14} />
        </button>
        <button
          onClick={() => onDelete(task.id)}
          className="p-1.5 hover:bg-red-100 dark:hover:bg-red-900 text-red-600 dark:text-red-400 rounded"
          title="Delete task"
        >
          <Trash2 size={14} />
        </button>
      </div>
    </div>
  )
}
