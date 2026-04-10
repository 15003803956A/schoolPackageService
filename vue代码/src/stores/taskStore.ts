import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import * as tasksApi from '@/api/tasks'
import type { CreateTaskPayload, Task, UpdateTaskPayload } from '@/types'
import { useUserStore } from '@/stores/userStore'

export const useTaskStore = defineStore('tasks', () => {
  const tasks = ref<Task[]>([])
  const loading = ref(false)

  const sortedTasks = computed(() => {
    return [...tasks.value].sort((left, right) => {
      return new Date(right.createdAt).getTime() - new Date(left.createdAt).getTime()
    })
  })

  const openTasks = computed(() => sortedTasks.value.filter((task) => task.status === 'open'))

  function applyTask(nextTask: Task) {
    const index = tasks.value.findIndex((task) => task.id === nextTask.id)

    if (index < 0) {
      tasks.value.unshift(nextTask)
      return
    }

    tasks.value.splice(index, 1, nextTask)
  }

  async function fetchTasks() {
    loading.value = true

    try {
      const response = await tasksApi.listTasks()

      if (response.code !== 0) {
        throw new Error(response.message)
      }

      tasks.value = response.data
      return response.data
    } finally {
      loading.value = false
    }
  }

  async function refreshTask(taskId: string) {
    const response = await tasksApi.getTask(taskId)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    applyTask(response.data)
    return response.data
  }

  async function publishTask(payload: CreateTaskPayload) {
    const userStore = useUserStore()
    const response = await tasksApi.createTask(payload, userStore.currentUser)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    tasks.value.unshift(response.data)
    return response.data
  }

  async function claimTask(taskId: string) {
    const userStore = useUserStore()
    const response = await tasksApi.claimTask(taskId, userStore.currentUser)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    applyTask(response.data)
    return response.data
  }

  async function completeTask(taskId: string) {
    const userStore = useUserStore()
    const response = await tasksApi.completeTask(taskId, userStore.currentUser)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    applyTask(response.data)
    return response.data
  }

  async function updateTask(taskId: string, payload: UpdateTaskPayload) {
    const response = await tasksApi.updateTask(taskId, payload)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    applyTask(response.data)
    return response.data
  }

  async function deleteTask(taskId: string) {
    const userStore = useUserStore()
    const response = await tasksApi.deleteTask(taskId, userStore.currentUser)

    if (response.code !== 0) {
      throw new Error(response.message)
    }

    tasks.value = tasks.value.filter((task) => task.id !== taskId)
  }

  async function forceComplete(taskId: string) {
    const userStore = useUserStore()
    const response = await tasksApi.forceCompleteTask(taskId, userStore.currentUser)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    applyTask(response.data)
    return response.data
  }

  function getTaskById(taskId: string) {
    return tasks.value.find((task) => task.id === taskId) ?? null
  }

  function getPublishedTasks(userId: string) {
    return sortedTasks.value.filter((task) => task.publisherId === userId)
  }

  function getAcceptedTasks(userId: string) {
    return sortedTasks.value.filter(
      (task) => task.assigneeId === userId && task.status !== 'completed',
    )
  }

  function getCompletedTasks(userId: string) {
    return sortedTasks.value.filter(
      (task) =>
        task.status === 'completed' &&
        (task.publisherId === userId || task.assigneeId === userId),
    )
  }

  return {
    tasks,
    loading,
    sortedTasks,
    openTasks,
    fetchTasks,
    refreshTask,
    publishTask,
    claimTask,
    completeTask,
    updateTask,
    deleteTask,
    forceComplete,
    getTaskById,
    getPublishedTasks,
    getAcceptedTasks,
    getCompletedTasks,
  }
})
