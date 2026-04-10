import http from '@/api/http'
import {
  createTaskRecord,
  readDatabase,
  sortTasks,
  updateDatabase,
} from '@/mock/database'
import { toLocalDateTimeValue } from '@/utils/format'
import type {
  ApiResponse,
  CreateTaskPayload,
  Task,
  UpdateTaskPayload,
  User,
} from '@/types'

const useMock = import.meta.env.VITE_USE_MOCK !== 'false'

function delay<T>(response: ApiResponse<T>, timeout = 220) {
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

function ensureActiveUser(user: User | null) {
  if (!user) {
    return '请先登录后再操作'
  }

  const database = readDatabase()
  const matchedUser = database.users.find((record) => record.id === user.id)

  if (!matchedUser || matchedUser.status === 'disabled') {
    return '当前账号不可用，请重新登录'
  }

  return ''
}

async function mockListTasks() {
  return delay(success(sortTasks(readDatabase().tasks)))
}

async function mockGetTask(id: string) {
  const matchedTask = readDatabase().tasks.find((task) => task.id === id) ?? null

  if (!matchedTask) {
    return delay(failure('任务不存在', null, 404))
  }

  return delay(success(matchedTask))
}

async function mockCreateTask(payload: CreateTaskPayload, user: User | null) {
  const userMessage = ensureActiveUser(user)

  if (userMessage) {
    return delay(failure(userMessage, null, 401))
  }

  if (
    !payload.title.trim() ||
    !payload.pickupLocation.trim() ||
    !payload.pickupCode.trim() ||
    !payload.deliveryLocation.trim()
  ) {
    return delay(failure('请填写完整的任务信息', null))
  }

  const createdTask = createTaskRecord({
    title: payload.title.trim(),
    pickupLocation: payload.pickupLocation.trim(),
    pickupCode: payload.pickupCode.trim(),
    deliveryLocation: payload.deliveryLocation.trim(),
    contact: payload.contact.trim(),
    deadline: payload.deadline,
    reward: Number(payload.reward),
    description: payload.description.trim(),
    status: 'open',
    publisherId: user!.id,
    publisherName: user!.username,
  })

  updateDatabase((draft) => {
    draft.tasks.unshift(createdTask)
  })

  return delay(success(createdTask, '任务发布成功'))
}

async function mockClaimTask(id: string, user: User | null) {
  const userMessage = ensureActiveUser(user)

  if (userMessage) {
    return delay(failure(userMessage, null, 401))
  }

  const updatedTask = updateDatabase((draft) => {
    const matchedTask = draft.tasks.find((task) => task.id === id)

    if (!matchedTask) {
      return null
    }

    if (matchedTask.publisherId === user!.id) {
      return 'own-task'
    }

    if (matchedTask.status !== 'open') {
      return 'not-open'
    }

    matchedTask.status = 'claimed'
    matchedTask.assigneeId = user!.id
    matchedTask.assigneeName = user!.username
    matchedTask.updatedAt = toLocalDateTimeValue(new Date())
    return matchedTask
  })

  if (updatedTask === 'own-task') {
    return delay(failure('不能接取自己发布的任务', null))
  }

  if (updatedTask === 'not-open') {
    return delay(failure('该任务已被接取，请刷新列表', null))
  }

  if (!updatedTask) {
    return delay(failure('任务不存在', null, 404))
  }

  return delay(success(updatedTask, '接单成功'))
}

async function mockCompleteTask(id: string, user: User | null) {
  const userMessage = ensureActiveUser(user)

  if (userMessage) {
    return delay(failure(userMessage, null, 401))
  }

  const updatedTask = updateDatabase((draft) => {
    const matchedTask = draft.tasks.find((task) => task.id === id)

    if (!matchedTask) {
      return null
    }

    if (matchedTask.assigneeId !== user!.id) {
      return 'forbidden'
    }

    matchedTask.status = 'completed'
    matchedTask.completedAt = toLocalDateTimeValue(new Date())
    matchedTask.updatedAt = toLocalDateTimeValue(new Date())
    return matchedTask
  })

  if (updatedTask === 'forbidden') {
    return delay(failure('只有接单人可以标记完成', null, 403))
  }

  if (!updatedTask) {
    return delay(failure('任务不存在', null, 404))
  }

  return delay(success(updatedTask, '任务已完成'))
}

async function mockUpdateTask(id: string, payload: UpdateTaskPayload) {
  const updatedTask = updateDatabase((draft) => {
    const matchedTask = draft.tasks.find((task) => task.id === id)

    if (!matchedTask) {
      return null
    }

    matchedTask.title = payload.title?.trim() || matchedTask.title
    matchedTask.pickupLocation = payload.pickupLocation?.trim() || matchedTask.pickupLocation
    matchedTask.pickupCode = payload.pickupCode?.trim() || matchedTask.pickupCode
    matchedTask.deliveryLocation = payload.deliveryLocation?.trim() || matchedTask.deliveryLocation
    matchedTask.contact = payload.contact?.trim() || matchedTask.contact
    matchedTask.deadline = payload.deadline || matchedTask.deadline
    matchedTask.reward = Number(payload.reward ?? matchedTask.reward)
    matchedTask.description = payload.description?.trim() ?? matchedTask.description
    matchedTask.updatedAt = toLocalDateTimeValue(new Date())
    return matchedTask
  })

  if (!updatedTask) {
    return delay(failure('任务不存在', null, 404))
  }

  return delay(success(updatedTask, '任务已更新'))
}

async function mockDeleteTask(id: string, user: User | null) {
  const userMessage = ensureActiveUser(user)

  if (userMessage) {
    return delay(failure(userMessage, null, 401))
  }

  const deleted = updateDatabase((draft) => {
    const index = draft.tasks.findIndex((task) => task.id === id)

    if (index < 0) {
      return 'not-found'
    }

    const matchedTask = draft.tasks[index]
    const isAdmin = user!.username === 'admin'
    const isPublisher = matchedTask.publisherId === user!.id

    if (!isAdmin && !isPublisher) {
      return 'forbidden'
    }

    if (!isAdmin && matchedTask.status !== 'open') {
      return 'not-open'
    }

    draft.tasks.splice(index, 1)
    return 'deleted'
  })

  if (deleted === 'not-found') {
    return delay(failure('任务不存在', null, 404))
  }

  if (deleted === 'forbidden') {
    return delay(failure('只能删除自己发布的任务', null, 403))
  }

  if (deleted === 'not-open') {
    return delay(failure('任务已被接取，当前不能删除', null, 400))
  }

  return delay(success(true, '任务已删除'))
}

async function mockForceCompleteTask(id: string, admin: User | null) {
  const updatedTask = updateDatabase((draft) => {
    const matchedTask = draft.tasks.find((task) => task.id === id)

    if (!matchedTask) {
      return null
    }

    if (!matchedTask.assigneeId && admin) {
      matchedTask.assigneeId = admin.id
      matchedTask.assigneeName = admin.username
    }

    matchedTask.status = 'completed'
    matchedTask.completedAt = toLocalDateTimeValue(new Date())
    matchedTask.updatedAt = toLocalDateTimeValue(new Date())
    return matchedTask
  })

  if (!updatedTask) {
    return delay(failure('任务不存在', null, 404))
  }

  return delay(success(updatedTask, '任务已强制完成'))
}

export async function listTasks() {
  if (useMock) {
    return mockListTasks()
  }

  const response = await http.get<ApiResponse<Task[]>>('/tasks')
  return response.data
}

export async function getTask(id: string) {
  if (useMock) {
    return mockGetTask(id)
  }

  const response = await http.get<ApiResponse<Task>>(`/tasks/${id}`)
  return response.data
}

export async function createTask(payload: CreateTaskPayload, user: User | null) {
  if (useMock) {
    return mockCreateTask(payload, user)
  }

  const response = await http.post<ApiResponse<Task>>('/tasks', payload)
  return response.data
}

export async function claimTask(id: string, user: User | null) {
  if (useMock) {
    return mockClaimTask(id, user)
  }

  const response = await http.post<ApiResponse<Task>>(`/tasks/${id}/claim`)
  return response.data
}

export async function completeTask(id: string, user: User | null) {
  if (useMock) {
    return mockCompleteTask(id, user)
  }

  const response = await http.post<ApiResponse<Task>>(`/tasks/${id}/complete`)
  return response.data
}

export async function updateTask(id: string, payload: UpdateTaskPayload) {
  if (useMock) {
    return mockUpdateTask(id, payload)
  }

  const response = await http.put<ApiResponse<Task>>(`/tasks/${id}`, payload)
  return response.data
}

export async function deleteTask(id: string, user: User | null) {
  if (useMock) {
    return mockDeleteTask(id, user)
  }

  const response = await http.delete<ApiResponse<boolean>>(`/tasks/${id}`)
  return response.data
}

export async function forceCompleteTask(id: string, admin: User | null) {
  if (useMock) {
    return mockForceCompleteTask(id, admin)
  }

  const response = await http.post<ApiResponse<Task>>(`/tasks/${id}/force-complete`)
  return response.data
}
