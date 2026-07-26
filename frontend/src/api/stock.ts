import request from './request'
import type { AddStockRequest, ApiResult, StockResponse } from '@/types'

/** 查询 SKU 库存 */
export function getStock(merchantId: number, skuId: number) {
  return request.get<ApiResult<StockResponse>>(`/merchants/${merchantId}/stocks/${skuId}`)
}

/** 商家加库存 */
export function addStock(merchantId: number, body: AddStockRequest) {
  return request.post<ApiResult<StockResponse>>(`/merchants/${merchantId}/stocks`, body)
}
