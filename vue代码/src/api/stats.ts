import http from '@/api/http'
import { getStatisticsSnapshot } from '@/mock/database'
import type { ApiResponse, Statistics } from '@/types'

const useMock = import.meta.env.VITE_USE_MOCK !== 'false'

function delay<T>(response: ApiResponse<T>, timeout = 120) {
  return new Promise<ApiResponse<T>>((resolve) => {
    window.setTimeout(() => resolve(response), timeout)
  })
}

export async function getStatistics() {
  if (useMock) {
    return delay({
      code: 0,
      message: 'ok',
      data: getStatisticsSnapshot(),
    })
  }

  const response = await http.get<ApiResponse<Statistics>>('/stats')
  return response.data
}
