/**
 * 全局 API 类型定义，与后端 Result 及各 BC DTO 对齐。
 */

/** 统一 API 响应包装 */
export interface ApiResult<T = unknown> {
  success: boolean
  code: string
  message: string
  data?: T
}

/** 健康检查 */
export interface HealthData {
  status: string
  service: string
}

/** 用户钱包 */
export interface WalletResponse {
  userId: number
  balance: number
  currency: string
  stub: boolean
}

/** 充值请求 */
export interface RechargeRequest {
  amount: number
  currency?: string
}

/** 商户钱包 */
export interface MerchantWalletResponse {
  merchantId: number
  balance: number
  currency: string
  stub: boolean
}

/** 钱包流水 */
export interface WalletLedgerResponse {
  ledgerId: number
  ownerType: string
  ownerId: number
  changeType: string
  amount: number
  balanceAfter: number
  currency: string
  bizRef?: string
  remark?: string
  createTime?: string
}

/** 商品（SKU + 库存） */
export interface ProductResponse {
  skuId: number
  merchantId: number
  name: string
  price: number
  quantity: number
  status: string
}

/** 上架商品请求 */
export interface CreateProductRequest {
  name: string
  price: number
  initialQuantity: number
}

/** 补货请求 */
export interface RestockRequest {
  quantity: number
}

/** 库存信息（兼容旧接口） */
export interface StockResponse {
  merchantId: number
  skuId: number
  skuName?: string
  quantity: number
  unitPrice?: number
  stub: boolean
}

/** 加库存请求 */
export interface AddStockRequest {
  skuId: number
  quantity: number
}

/** 创建订单请求 */
export interface CreateOrderRequest {
  userId: number
  merchantId: number
  skuId: number
  quantity: number
}

/** 订单响应 */
export interface OrderResponse {
  orderId: number
  userId: number
  merchantId: number
  skuId: number
  quantity: number
  totalAmount: number
  status: string
  stub: boolean
  createTime?: string
  expireAt?: string
}

/** 日结响应 */
export interface SettlementResponse {
  merchantId: number
  settlementDate: string
  soldAmount: number
  accountBalance: number
  matched: boolean
  status: string
  stub: boolean
}
