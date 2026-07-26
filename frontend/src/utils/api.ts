import type { AxiosResponse } from 'axios'
import type { ApiResult } from '@/types'

/**
 * 解包后端 Result，失败时抛出业务错误信息。
 */
export function unwrap<T>(response: AxiosResponse<ApiResult<T>>): T {
  const body = response.data
  if (!body.success) {
    throw new Error(body.message || '请求失败')
  }
  return body.data as T
}

/** 格式化为两位小数金额展示 */
export function formatMoney(value?: number | null): string {
  if (value == null || Number.isNaN(value)) return '-'
  return Number(value).toFixed(2)
}

/** 今天日期 yyyy-MM-dd */
export function todayString(): string {
  return new Date().toISOString().slice(0, 10)
}

/** 生成简单幂等键 */
export function newIdempotencyKey(prefix = 'web'): string {
  return `${prefix}-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`
}
