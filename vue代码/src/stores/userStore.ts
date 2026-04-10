import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import * as authApi from '@/api/auth'
import * as usersApi from '@/api/users'
import type { LoginPayload, RegisterPayload, UpdateProfilePayload, User } from '@/types'
import {
  claimActiveSession,
  clearStoredSession,
  isActiveSessionOwnedByCurrentTab,
  readActiveSession,
  readStoredToken,
  readStoredUser,
  releaseActiveSession,
  writeStoredSession,
} from '@/utils/storage'

export const useUserStore = defineStore('user', () => {
  const token = ref(readStoredToken())
  const currentUser = ref<User | null>(readStoredUser())
  const initialized = ref(false)

  const isAuthenticated = computed(() => Boolean(token.value && currentUser.value))
  const isAdmin = computed(() => currentUser.value?.username === 'admin')

  function resetSessionState() {
    token.value = ''
    currentUser.value = null
  }

  function releaseCurrentAccount() {
    const username = currentUser.value?.username ?? ''

    if (username) {
      releaseActiveSession(username)
    }
  }

  function applySession(nextToken: string, nextUser: User) {
    const previousUsername = currentUser.value?.username ?? ''

    if (previousUsername && previousUsername !== nextUser.username) {
      releaseActiveSession(previousUsername)
    }

    token.value = nextToken
    currentUser.value = nextUser
    writeStoredSession(nextToken, nextUser)
    claimActiveSession(nextUser)
  }

  function logout() {
    releaseCurrentAccount()
    resetSessionState()
    clearStoredSession()
    initialized.value = true
  }

  function logoutLocal() {
    releaseCurrentAccount()
    resetSessionState()
    clearStoredSession()
    initialized.value = true
  }

  async function restoreSession() {
    if (!token.value || !currentUser.value) {
      resetSessionState()
      clearStoredSession()
      initialized.value = true
      return
    }

    const activeSession = readActiveSession(currentUser.value.username)

    if (activeSession && !isActiveSessionOwnedByCurrentTab(currentUser.value.username)) {
      logoutLocal()
      return
    }

    const response = await authApi.profile(token.value)

    if (response.code !== 0 || !response.data) {
      logout()
      initialized.value = true
      return
    }

    applySession(response.data.token, response.data.user)
    initialized.value = true
  }

  async function login(payload: LoginPayload) {
    const response = await authApi.login(payload)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    applySession(response.data.token, response.data.user)
    return response.data
  }

  async function register(payload: RegisterPayload) {
    const response = await authApi.register(payload)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    applySession(response.data.token, response.data.user)
    return response.data
  }

  async function updateProfile(payload: UpdateProfilePayload) {
    if (!currentUser.value) {
      throw new Error('请先登录后再操作')
    }

    const response = await usersApi.updateProfile(currentUser.value.id, payload)

    if (response.code !== 0 || !response.data) {
      throw new Error(response.message)
    }

    if (!token.value) {
      throw new Error('登录状态已失效，请重新登录')
    }

    applySession(token.value, response.data)
    return response.data
  }

  function hasSessionConflict() {
    if (!currentUser.value) {
      return false
    }

    return !isActiveSessionOwnedByCurrentTab(currentUser.value.username)
  }

  function releaseSessionOnPageLeave() {
    releaseCurrentAccount()
  }

  return {
    token,
    currentUser,
    initialized,
    isAuthenticated,
    isAdmin,
    login,
    logout,
    logoutLocal,
    register,
    updateProfile,
    restoreSession,
    hasSessionConflict,
    releaseSessionOnPageLeave,
  }
})
