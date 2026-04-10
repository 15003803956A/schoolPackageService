import http from '@/api/http'
import {
  createNotificationRecord,
  readDatabase,
  sortNotifications,
  updateDatabase,
} from '@/mock/database'
import type {
  ApiResponse,
  AppNotification,
  CreateNotificationPayload,
  User,
} from '@/types'

const useMock = import.meta.env.VITE_USE_MOCK !== 'false'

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

async function mockListNotifications() {
  return delay(success(sortNotifications(readDatabase().notifications)))
}

async function mockCreateNotification(
  payload: CreateNotificationPayload,
  admin: User | null,
): Promise<ApiResponse<AppNotification | null>> {
  if (!admin || admin.username !== 'admin') {
    return delay(failure('无权限发布通知', null, 403))
  }

  const content = payload.content.trim()

  if (!content) {
    return delay(failure('通知内容不能为空', null))
  }

  if (!payload.publishAt) {
    return delay(failure('通知时间不能为空', null))
  }

  const createdNotification = createNotificationRecord({
    content,
    publishAt: payload.publishAt,
    createdById: admin.id,
    createdByName: admin.username,
  })

  updateDatabase((draft) => {
    draft.notifications.unshift(createdNotification)
  })

  return delay(success(createdNotification, '通知已发送'))
}

async function mockDeleteNotification(notificationId: string) {
  const deleted = updateDatabase((draft) => {
    const index = draft.notifications.findIndex((item) => item.id === notificationId)

    if (index < 0) {
      return false
    }

    draft.notifications.splice(index, 1)
    return true
  })

  if (!deleted) {
    return delay(failure('通知不存在', false, 404))
  }

  return delay(success(true, '通知已删除'))
}

export async function listNotifications() {
  if (useMock) {
    return mockListNotifications()
  }

  const response = await http.get<ApiResponse<AppNotification[]>>('/notifications')
  return response.data
}

export async function createNotification(
  payload: CreateNotificationPayload,
  admin: User | null,
) {
  if (useMock) {
    return mockCreateNotification(payload, admin)
  }

  const response = await http.post<ApiResponse<AppNotification>>('/notifications', payload)
  return response.data
}

export async function deleteNotification(notificationId: string) {
  if (useMock) {
    return mockDeleteNotification(notificationId)
  }

  const response = await http.delete<ApiResponse<boolean>>(`/notifications/${notificationId}`)
  return response.data
}
