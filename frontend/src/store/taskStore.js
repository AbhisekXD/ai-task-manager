import { create } from 'zustand'

export const useTaskStore = create((set) => ({
  tasks: [],
  totalElements: 0,
  totalPages: 0,
  page: 0,
  isLoading: false,
  error: null,

  filters: {
    status: '',
    priority: '',
    search: '',
  },

  setTasksPage: ({ content, totalElements, totalPages, number }) =>
    set({
      tasks: content,
      totalElements,
      totalPages,
      page: number,
    }),

  addTask: (task) =>
    set((state) => ({
      tasks: [task, ...state.tasks],
      totalElements: state.totalElements + 1,
    })),

  updateTask: (id, updates) =>
    set((state) => ({
      tasks: state.tasks.map((t) => (t.id === id ? { ...t, ...updates } : t)),
    })),

  removeTask: (id) =>
    set((state) => ({
      tasks: state.tasks.filter((t) => t.id !== id),
      totalElements: Math.max(0, state.totalElements - 1),
    })),

  setFilters: (filters) =>
    set((state) => ({ filters: { ...state.filters, ...filters } })),

  setLoading: (isLoading) => set({ isLoading }),

  setError: (error) => set({ error }),
}))
