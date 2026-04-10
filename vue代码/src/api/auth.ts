import http from '@/api/http'
import {
  createToken,
  createUserRecord,
  getUserIdFromToken,
  readDatabase,
  sanitizeUser,
  updateDatabase,
} from '@/mock/database'
import type { ApiResponse, AuthSession, LoginPayload, RegisterPayload } from '@/types'

const useMock = import.meta.env.VITE_USE_MOCK !== 'false'
const RESERVED_ADMIN_USERNAME = 'admin'

function delay<T>(response: ApiResponse<T>, timeout = 260) {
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

async function mockRegister(payload: RegisterPayload): Promise<ApiResponse<AuthSession | null>> {
  const username = payload.username.trim()
  const email = payload.email.trim()
  const password = payload.password.trim()

  if (!username) {
    return delay(failure('用户名不能为空', null))
  }

  if (username === RESERVED_ADMIN_USERNAME) {
    return delay(failure('admin 为保留用户名，不能注册', null))
  }

  if (password.length <= 6) {
    return delay(failure('密码长度必须大于 6 位', null))
  }

  const database = readDatabase()
  const exists = database.users.some(
    (user) => user.username === username || user.email === email,
  )

  if (exists) {
    return delay(failure('用户名或邮箱已存在', null))
  }

  const newUser = createUserRecord({
    username,
    email,
    password,
    status: 'active',
  })

  updateDatabase((draft) => {
    draft.users.unshift(newUser)
  })

  return delay(
    success<AuthSession>(
      {
        token: createToken(newUser.id),
        user: sanitizeUser(newUser),
      },
      '注册成功',
    ),
  )
}

async function mockLogin(payload: LoginPayload): Promise<ApiResponse<AuthSession | null>> {
  const database = readDatabase()
  const matchedUser = database.users.find(
    (user) => user.username === payload.username.trim() && user.password === payload.password.trim(),
  )

  if (!matchedUser) {
    return delay(failure('用户名或密码错误', null))
  }

  if (matchedUser.status === 'disabled') {
    return delay(failure('该账号已被停用，请联系管理员', null, 403))
  }

  return delay(
    success<AuthSession>(
      {
        token: createToken(matchedUser.id),
        user: sanitizeUser(matchedUser),
      },
      '登录成功',
    ),
  )
}

async function mockProfile(token: string): Promise<ApiResponse<AuthSession | null>> {
  const userId = getUserIdFromToken(token)
  const database = readDatabase()
  const matchedUser = database.users.find((user) => user.id === userId)

  if (!matchedUser || matchedUser.status === 'disabled') {
    return delay(failure('登录状态已失效，请重新登录', null, 401))
  }

  return delay(
    success<AuthSession>({
      token,
      user: sanitizeUser(matchedUser),
    }),
    120,
  )
}

export async function register(payload: RegisterPayload): Promise<ApiResponse<AuthSession | null>> {
  if (useMock) {
    return mockRegister(payload)
  }

  const response = await http.post<ApiResponse<AuthSession>>('/auth/register', payload)
  return response.data
}

export async function login(payload: LoginPayload): Promise<ApiResponse<AuthSession | null>> {
  if (useMock) {
    return mockLogin(payload)
  }

  const response = await http.post<ApiResponse<AuthSession>>('/auth/login', payload)
  return response.data
}

export async function profile(token: string): Promise<ApiResponse<AuthSession | null>> {
  if (useMock) {
    return mockProfile(token)
  }

  const response = await http.get<ApiResponse<AuthSession>>('/auth/profile', {
    headers: {
      Authorization: `Bearer ${token}`,
    },
    silent: true,
  })

  return response.data
}
