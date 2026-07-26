import request from './request'
import type { ApiResult, CreateOrderRequest, OrderResponse } from '@/types'

/** 创建待付款订单 */
export function createOrder(body: CreateOrderRequest) {
  return request.post<ApiResult<OrderResponse>>('/orders', body)
}

/** 查询订单 */
export function getOrder(orderId: number) {
  return request.get<ApiResult<OrderResponse>>(`/orders/${orderId}`)
}

/** 查询用户订单列表 */
export function listUserOrders(userId: number) {
  return request.get<ApiResult<OrderResponse[]>>(`/users/${userId}/orders`)
}

/** 支付待付款订单 */
export function payOrder(orderId: number, userId: number) {
  return request.post<ApiResult<OrderResponse>>(`/orders/${orderId}/pay`, { userId })
}
