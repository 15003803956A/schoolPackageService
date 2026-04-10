import axios from 'axios'
import { ElMessage } from 'element-plus'
import { readStoredToken } from '@/utils/storage'
import type { ApiResponse } from '@/types'

declare module 'axios' {
  interface AxiosRequestConfig {
    silent?: boolean
  }

  interface InternalAxiosRequestConfig {
    silent?: boolean
  }
}

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/api',
  timeout: 8_000,
})

http.interceptors.request.use((config) => {
  const token = readStoredToken()

  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }

  return config
})

http.interceptors.response.use(
  (response) => response,
  (error) => {
    const response = error.response?.data as ApiResponse<unknown> | undefined
    const message = response?.message ?? error.message ?? '请求失败，请稍后再试'

    if (!error.config?.silent) {
      ElMessage.error(message)
    }

    return Promise.reject(error)
  },
)

export default http
