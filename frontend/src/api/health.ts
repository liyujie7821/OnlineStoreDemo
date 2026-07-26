import request from './request'
import type { ApiResult, HealthData } from '@/types'

/** 健康检查 */
export function checkHealth() {
  return request.get<ApiResult<HealthData>>('/health')
}
