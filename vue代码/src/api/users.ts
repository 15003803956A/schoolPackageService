import http from '@/api/http'
import { getSafeUsers, readDatabase, sanitizeUser, updateDatabase } from '@/mock/database'
import type { ApiResponse, UpdateProfilePayload, User, UserStatus } from '@/types'

const useMock = import.meta.env.VITE_USE_MOCK !== 'false'
const RESERVED_ADMIN_USERNAME = 'admin'

function delay<T>(response: ApiResponse<T>, timeout = 180) {
  return new Promise<ApiResponse<T>>((resolve) => {
    window.setTimeout(() => resolve(response), timeout)
  })
}

function success<T>(data: T, message = 'ok'): ApiResponse<T> {
  return { code: 0, message, data }
}

function failure<T>(message: string, data: T, code = 400): ApiResponse<T> {
  return { code, message, data }
}

async function mockListUsers() {
  return delay(success(getSafeUsers()))
}

async function mockUpdateUserStatus(userId: string, status: UserStatus) {
  const targetUser = readDatabase().users.find((user) => user.id === userId)

  if (!targetUser) {
    return delay(failure('用户不存在', null, 404))
  }

  if (targetUser.username === 'admin' && status === 'disabled') {
    return delay(failure('管理员账号不能被停用', null))
  }

  const updatedUser = updateDatabase((draft) => {
    const matchedUser = draft.users.find((user) => user.id === userId)

    if (!matchedUser) {
      return null
    }

    matchedUser.status = status
    return sanitizeUser(matchedUser)
  })

  if (!updatedUser) {
    return delay(failure('用户不存在', null, 404))
  }

  return delay(success(updatedUser, '用户状态已更新'))
}

async function mockUpdateProfile(userId: string, payload: UpdateProfilePayload) {
  const username = payload.username.trim()
  const email = payload.email.trim()
  const password = payload.password?.trim() ?? ''
  const database = readDatabase()
  const currentUser = database.users.find((user) => user.id === userId)

  if (!currentUser) {
    return delay(failure('用户不存在', null, 404))
  }

  if (!username) {
    return delay(failure('用户名不能为空', null))
  }

  if (username === RESERVED_ADMIN_USERNAME && currentUser.username !== RESERVED_ADMIN_USERNAME) {
    return delay(failure('admin 为保留用户名，不能修改为该名称', null))
  }

  const duplicatedUser = database.users.find((user) => {
    if (user.id === userId) {
      return false
    }

    return user.username === username || user.email === email
  })

  if (duplicatedUser) {
    return delay(failure('用户名或邮箱已存在', null))
  }

  if (password && password.length <= 6) {
    return delay(failure('密码长度必须大于 6 位', null))
  }

  const previousUsername = currentUser.username
  const updatedUser = updateDatabase((draft) => {
    const matchedUser = draft.users.find((user) => user.id === userId)

    if (!matchedUser) {
      return null
    }

    matchedUser.username = username
    matchedUser.email = email

    if (password) {
      matchedUser.password = password
    }

    for (const task of draft.tasks) {
      if (task.publisherId === userId) {
        task.publisherName = username
      }

      if (task.assigneeId === userId) {
        task.assigneeName = username
      }
    }

    return sanitizeUser(matchedUser)
  })

  if (!updatedUser) {
    return delay(failure('用户不存在', null, 404))
  }

  const message = previousUsername === username ? '个人信息已更新' : '个人信息和任务关联昵称已更新'
  return delay(success(updatedUser, message))
}

export async function listUsers() {
  if (useMock) {
    return mockListUsers()
  }

  const response = await http.get<ApiResponse<User[]>>('/users')
  return response.data
}

export async function updateUserStatus(userId: string, status: UserStatus) {
  if (useMock) {
    return mockUpdateUserStatus(userId, status)
  }

  const response = await http.patch<ApiResponse<User>>(`/users/${userId}/status`, { status })
  return response.data
}

export async function updateProfile(userId: string, payload: UpdateProfilePayload) {
  if (useMock) {
    return mockUpdateProfile(userId, payload)
  }

  const response = await http.put<ApiResponse<User>>(`/users/${userId}/profile`, payload)
  return response.data
}
