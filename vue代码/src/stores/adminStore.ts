import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import * as statsApi from '@/api/stats'
import * as usersApi from '@/api/users'
import type { Statistics, User, UserStatus } from '@/types'

const emptyStatistics: Statistics = {
  totalTasks: 0,
  openTasks: 0,
  claimedTasks: 0,
  completedTasks: 0,
  totalUsers: 0,
  activeUsers: 0,
  disabledUsers: 0,
}

export const useAdminStore = defineStore('admin', () => {
  const statistics = ref<Statistics>({ ...emptyStatistics })
  const users = ref<User[]>([])
  const loading = ref(false)

  const activeUsers = computed(() => users.value.filter((user) => user.status === 'active'))

  async function fetchStatistics() {
    const response = await statsApi.getStatistics()

    if (response.code !== 0) {
      throw new Error(response.message)
    }

    statistics.value = response.data
    return response.data
  }

  async function fetchUsers() {
    loading.value = true

    try {
      const response = await usersApi.listUsers()

      if (response.code !== 0) {
        throw new Error(response.message)
      }

      users.value = response.data
      return response.data
    } finally {
      loading.value = false
    }
  }

  async function setUserStatus(userId: string, status: UserStatus) {
    const response = await usersApi.updateUserStatus(userId, status)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    const index = users.value.findIndex((user) => user.id === userId)

    if (index >= 0) {
      users.value.splice(index, 1, response.data)
    }

    await fetchStatistics()
    return response.data
  }

  return {
    statistics,
    users,
    loading,
    activeUsers,
    fetchStatistics,
    fetchUsers,
    setUserStatus,
  }
})
