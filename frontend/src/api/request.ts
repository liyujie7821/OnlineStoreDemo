/**
 * Axios 实例：开发模式由 Vite 代理 /api → store-server:8080。
 */
import axios from 'axios'
import type { ApiResult } from '@/types'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 15000,
})

/** 将后端 4xx/5xx 响应中的业务 message 透传给调用方 */
request.interceptors.response.use(
  response => response,
  error => {
    if (axios.isAxiosError(error) && error.response?.data) {
      const body = error.response.data as ApiResult<unknown>
      if (body?.message) {
        return Promise.reject(new Error(body.message))
      }
    }
    return Promise.reject(error)
  },
)

export default request
