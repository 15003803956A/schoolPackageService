import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import * as notificationsApi from '@/api/notifications'
import type { AppNotification, CreateNotificationPayload } from '@/types'
import {
  readNotificationReadIds,
  writeNotificationReadIds,
} from '@/utils/storage'
import { useUserStore } from '@/stores/userStore'

export const useNotificationStore = defineStore('notifications', () => {
  const notifications = ref<AppNotification[]>([])
  const loading = ref(false)
  const readIds = ref<string[]>([])
  const readOwnerId = ref('')

  const unreadCount = computed(() => {
    const viewed = new Set(readIds.value)
    return notifications.value.filter((item) => !viewed.has(item.id)).length
  })

  const hasUnread = computed(() => unreadCount.value > 0)

  function normalizeReadIds() {
    if (!readOwnerId.value) {
      return
    }

    const availableIds = new Set(notifications.value.map((item) => item.id))
    const nextReadIds = readIds.value.filter((id) => availableIds.has(id))
    readIds.value = nextReadIds
    writeNotificationReadIds(readOwnerId.value, nextReadIds)
  }

  function loadReadState(userId: string) {
    readOwnerId.value = userId
    readIds.value = readNotificationReadIds(userId)
  }

  function resetReadState() {
    readOwnerId.value = ''
    readIds.value = []
  }

  async function fetchNotifications() {
    loading.value = true

    try {
      const response = await notificationsApi.listNotifications()

      if (response.code !== 0) {
        throw new Error(response.message)
      }

      notifications.value = response.data
      normalizeReadIds()
      return response.data
    } finally {
      loading.value = false
    }
  }

  async function initializeForUser(userId: string) {
    if (!userId) {
      resetReadState()
      return
    }

    loadReadState(userId)
    await fetchNotifications()
  }

  function markAllAsRead() {
    if (!readOwnerId.value) {
      return
    }

    const nextReadIds = notifications.value.map((item) => item.id)
    readIds.value = nextReadIds
    writeNotificationReadIds(readOwnerId.value, nextReadIds)
  }

  async function createNotification(payload: CreateNotificationPayload) {
    const userStore = useUserStore()
    const response = await notificationsApi.createNotification(payload, userStore.currentUser)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    notifications.value.unshift(response.data)
    normalizeReadIds()
    return response.data
  }

  async function deleteNotification(notificationId: string) {
    const response = await notificationsApi.deleteNotification(notificationId)

    if (response.code !== 0) {
      throw new Error(response.message)
    }

    notifications.value = notifications.value.filter((item) => item.id !== notificationId)
    normalizeReadIds()
  }

  return {
    notifications,
    loading,
    unreadCount,
    hasUnread,
    fetchNotifications,
    initializeForUser,
    markAllAsRead,
    createNotification,
    deleteNotification,
    resetReadState,
  }
})
