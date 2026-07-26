import request from './request'
import type { ApiResult, MerchantWalletResponse, RechargeRequest, WalletLedgerResponse, WalletResponse } from '@/types'

/** 查询用户钱包 */
export function getUserWallet(userId: number) {
  return request.get<ApiResult<WalletResponse>>(`/users/${userId}/wallet`)
}

/** 查询用户钱包流水 */
export function listUserLedgers(userId: number) {
  return request.get<ApiResult<WalletLedgerResponse[]>>(`/users/${userId}/wallet/ledgers`)
}

/** 用户充值（可选幂等键） */
export function rechargeUser(userId: number, body: RechargeRequest, idempotencyKey?: string) {
  return request.post<ApiResult<WalletResponse>>(`/users/${userId}/wallet/recharges`, body, {
    headers: idempotencyKey ? { 'Idempotency-Key': idempotencyKey } : undefined,
  })
}

/** 查询商户钱包 */
export function getMerchantWallet(merchantId: number) {
  return request.get<ApiResult<MerchantWalletResponse>>(`/merchants/${merchantId}/wallet`)
}

/** 查询商户钱包流水 */
export function listMerchantLedgers(merchantId: number) {
  return request.get<ApiResult<WalletLedgerResponse[]>>(`/merchants/${merchantId}/wallet/ledgers`)
}
