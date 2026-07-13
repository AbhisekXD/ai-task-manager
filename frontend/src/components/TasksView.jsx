import { useEffect, useState, useCallback } from 'react'
import { Plus, Search } from 'lucide-react'
import { useTaskStore } from '../store/taskStore'
import { api } from '../services/api'
import TaskItem from './TaskItem'
import TaskForm from './TaskForm'

export default function TasksView() {
  const tasks = useTaskStore((state) => state.tasks)
  const totalElements = useTaskStore((state) => state.totalElements)
  const totalPages = useTaskStore((state) => state.totalPages)
  const page = useTaskStore((state) => state.page)
  const filters = useTaskStore((state) => state.filters)
  const isLoading = useTaskStore((state) => state.isLoading)
  const error = useTaskStore((state) => state.error)
  const setTasksPage = useTaskStore((state) => state.setTasksPage)
  const addTask = useTaskStore((state) => state.addTask)
  const updateTask = useTaskStore((state) => state.updateTask)
  const removeTask = useTaskStore((state) => state.removeTask)
  const setFilters = useTaskStore((state) => state.setFilters)
  const setLoading = useTaskStore((state) => state.setLoading)
  const setError = useTaskStore((state) => state.setError)

  const [showForm, setShowForm] = useState(false)
  const [editingTask, setEditingTask] = useState(null)
  const [searchInput, setSearchInput] = useState('')

  const loadTasks = useCallback(
    async (targetPage = 0) => {
      setLoading(true)
      try {
        const result = await api.fetchTasks({ ...filters, page: targetPage })
        setTasksPage(result)
        setError(null)
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    },
    [filters, setTasksPage, setLoading, setError]
  )

  useEffect(() => {
    loadTasks(0)
  }, [filters, loadTasks])

  // Debounce search input into the filters object
  useEffect(() => {
    const handle = setTimeout(() => {
      if (searchInput !== filters.search) {
        setFilters({ search: searchInput })
      }
    }, 400)
    return () => clearTimeout(handle)
  }, [searchInput, filters.search, setFilters])

  const handleCreate = async (payload) => {
    try {
      const created = await api.createTask(payload)
      addTask(created)
      setShowForm(false)
    } catch (err) {
      setError(err.message)
    }
  }

  const handleUpdate = async (payload) => {
    try {
      const updated = await api.updateTask(editingTask.id, payload)
      updateTask(editingTask.id, updated)
      setEditingTask(null)
    } catch (err) {
      setError(err.message)
    }
  }

  const handleStatusChange = async (id, status) => {
    try {
      const updated = await api.updateTaskStatus(id, status)
      updateTask(id, updated)
    } catch (err) {
      setError(err.message)
    }
  }

  const handleDelete = async (id) => {
    if (!confirm('Delete this task?')) return
    try {
      await api.deleteTask(id)
      removeTask(id)
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="flex-1 flex flex-col overflow-hidden bg-white dark:bg-gray-900">
      <div className="p-4 border-b border-gray-200 dark:border-gray-800 space-y-3">
        <div className="flex items-center gap-2">
          <div className="relative flex-1">
            <Search
              size={16}
              className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"
            />
            <input
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
              placeholder="Search tasks..."
              className="w-full pl-9 pr-3 py-2 text-sm bg-gray-100 dark:bg-gray-800 border border-gray-300 dark:border-gray-700 rounded-lg focus:outline-none focus:border-blue-500"
            />
          </div>

          <select
            value={filters.status}
            onChange={(e) => setFilters({ status: e.target.value })}
            className="text-sm bg-gray-100 dark:bg-gray-800 border border-gray-300 dark:border-gray-700 rounded-lg px-2 py-2 focus:outline-none"
          >
            <option value="">All statuses</option>
            <option value="TODO">To do</option>
            <option value="IN_PROGRESS">In progress</option>
            <option value="DONE">Done</option>
          </select>

          <select
            value={filters.priority}
            onChange={(e) => setFilters({ priority: e.target.value })}
            className="text-sm bg-gray-100 dark:bg-gray-800 border border-gray-300 dark:border-gray-700 rounded-lg px-2 py-2 focus:outline-none"
          >
            <option value="">All priorities</option>
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
          </select>

          <button
            onClick={() => setShowForm(true)}
            className="flex items-center gap-1.5 px-3 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm shrink-0"
          >
            <Plus size={16} />
            New Task
          </button>
        </div>

        {error && <p className="text-sm text-red-500">{error}</p>}
      </div>

      <div className="flex-1 overflow-y-auto">
        {isLoading ? (
          <div className="flex items-center justify-center h-full text-gray-500">
            Loading tasks...
          </div>
        ) : tasks.length === 0 ? (
          <div className="flex items-center justify-center h-full text-gray-500 dark:text-gray-400">
            No tasks found. Create one to get started!
          </div>
        ) : (
          tasks.map((task) => (
            <TaskItem
              key={task.id}
              task={task}
              onStatusChange={handleStatusChange}
              onEdit={setEditingTask}
              onDelete={handleDelete}
            />
          ))
        )}
      </div>

      {totalPages > 1 && (
        <div className="flex items-center justify-between px-4 py-3 border-t border-gray-200 dark:border-gray-800 text-sm">
          <span className="text-gray-500">
            {totalElements} task{totalElements !== 1 ? 's' : ''}
          </span>
          <div className="flex gap-2">
            <button
              onClick={() => loadTasks(page - 1)}
              disabled={page === 0}
              className="px-3 py-1 rounded border border-gray-300 dark:border-gray-700 disabled:opacity-40"
            >
              Previous
            </button>
            <span className="px-2">
              {page + 1} / {totalPages}
            </span>
            <button
              onClick={() => loadTasks(page + 1)}
              disabled={page + 1 >= totalPages}
              className="px-3 py-1 rounded border border-gray-300 dark:border-gray-700 disabled:opacity-40"
            >
              Next
            </button>
          </div>
        </div>
      )}

      {showForm && (
        <TaskForm onSave={handleCreate} onCancel={() => setShowForm(false)} />
      )}
      {editingTask && (
        <TaskForm
          task={editingTask}
          onSave={handleUpdate}
          onCancel={() => setEditingTask(null)}
        />
      )}
    </div>
  )
}
