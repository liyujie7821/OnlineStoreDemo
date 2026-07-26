import request from './request'
import type { ApiResult, SettlementResponse } from '@/types'

/** 查询日结 */
export function getSettlement(merchantId: number, date?: string) {
  return request.get<ApiResult<SettlementResponse>>(`/merchants/${merchantId}/settlements`, {
    params: date ? { date } : undefined,
  })
}

/** 执行日结 */
export function runSettlement(merchantId: number, date?: string) {
  return request.post<ApiResult<SettlementResponse>>(`/merchants/${merchantId}/settlements/run`, null, {
    params: date ? { date } : undefined,
  })
}
