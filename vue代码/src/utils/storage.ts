import type { User } from '@/types'

export const STORAGE_KEYS = {
  token: 'campus-express-token',
  currentUser: 'campus-express-current-user',
  tabId: 'campus-express-tab-id',
  activeSessions: 'campus-express-active-sessions',
  database: 'campus-express-database',
  notificationReadMap: 'campus-express-notification-read-map',
} as const

export function getTabId() {
  const existing = sessionStorage.getItem(STORAGE_KEYS.tabId)

  if (existing) {
    return existing
  }

  const nextId =
    typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function'
      ? crypto.randomUUID()
      : `tab-${Date.now()}-${Math.random().toString(16).slice(2)}`

  sessionStorage.setItem(STORAGE_KEYS.tabId, nextId)
  return nextId
}

export function readStoredToken() {
  return sessionStorage.getItem(STORAGE_KEYS.token) ?? ''
}

export function readStoredUser() {
  const raw = sessionStorage.getItem(STORAGE_KEYS.currentUser)

  if (!raw) {
    return null
  }

  try {
    return JSON.parse(raw) as User
  } catch {
    sessionStorage.removeItem(STORAGE_KEYS.currentUser)
    return null
  }
}

export function writeStoredSession(token: string, user: User) {
  sessionStorage.setItem(STORAGE_KEYS.token, token)
  sessionStorage.setItem(STORAGE_KEYS.currentUser, JSON.stringify(user))

  // Clear legacy shared session data from earlier versions.
  localStorage.removeItem(STORAGE_KEYS.token)
  localStorage.removeItem(STORAGE_KEYS.currentUser)
}

export function clearStoredSession() {
  sessionStorage.removeItem(STORAGE_KEYS.token)
  sessionStorage.removeItem(STORAGE_KEYS.currentUser)
  localStorage.removeItem(STORAGE_KEYS.token)
  localStorage.removeItem(STORAGE_KEYS.currentUser)
}

type NotificationReadMap = Record<string, string[]>
type ActiveSessionRecord = {
  tabId: string
  userId: string
  username: string
  updatedAt: string
}
type ActiveSessionMap = Record<string, ActiveSessionRecord>

function readActiveSessionMap() {
  const raw = localStorage.getItem(STORAGE_KEYS.activeSessions)

  if (!raw) {
    return {} as ActiveSessionMap
  }

  try {
    return JSON.parse(raw) as ActiveSessionMap
  } catch {
    localStorage.removeItem(STORAGE_KEYS.activeSessions)
    return {} as ActiveSessionMap
  }
}

function writeActiveSessionMap(map: ActiveSessionMap) {
  localStorage.setItem(STORAGE_KEYS.activeSessions, JSON.stringify(map))
}

export function readActiveSession(username: string) {
  if (!username) {
    return null
  }

  const map = readActiveSessionMap()
  return map[username] ?? null
}

export function claimActiveSession(user: User) {
  const username = user.username.trim()

  if (!username) {
    return
  }

  const map = readActiveSessionMap()
  map[username] = {
    tabId: getTabId(),
    userId: user.id,
    username,
    updatedAt: new Date().toISOString(),
  }
  writeActiveSessionMap(map)
}

export function releaseActiveSession(username: string) {
  if (!username) {
    return
  }

  const map = readActiveSessionMap()
  const matched = map[username]

  if (!matched || matched.tabId !== getTabId()) {
    return
  }

  delete map[username]
  writeActiveSessionMap(map)
}

export function isActiveSessionOwnedByCurrentTab(username: string) {
  const matched = readActiveSession(username)
  return Boolean(matched && matched.tabId === getTabId())
}

function readNotificationReadMap() {
  const raw = localStorage.getItem(STORAGE_KEYS.notificationReadMap)

  if (!raw) {
    return {} as NotificationReadMap
  }

  try {
    return JSON.parse(raw) as NotificationReadMap
  } catch {
    localStorage.removeItem(STORAGE_KEYS.notificationReadMap)
    return {} as NotificationReadMap
  }
}

export function readNotificationReadIds(userId: string) {
  if (!userId) {
    return [] as string[]
  }

  const map = readNotificationReadMap()
  return Array.isArray(map[userId]) ? map[userId] : []
}

export function writeNotificationReadIds(userId: string, ids: string[]) {
  if (!userId) {
    return
  }

  const map = readNotificationReadMap()
  map[userId] = [...new Set(ids)]
  localStorage.setItem(STORAGE_KEYS.notificationReadMap, JSON.stringify(map))
}
