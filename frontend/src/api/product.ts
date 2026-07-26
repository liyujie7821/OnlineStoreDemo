import request from './request'
import type { ApiResult, CreateProductRequest, ProductResponse, RestockRequest } from '@/types'

/** 用户端：在售商品列表 */
export function listCatalog() {
  return request.get<ApiResult<ProductResponse[]>>('/products')
}

/** 商家端：本店商品列表 */
export function listMerchantProducts(merchantId: number) {
  return request.get<ApiResult<ProductResponse[]>>(`/merchants/${merchantId}/products`)
}

/** 上架新商品 */
export function createProduct(merchantId: number, body: CreateProductRequest) {
  return request.post<ApiResult<ProductResponse>>(`/merchants/${merchantId}/products`, body)
}

/** 已有商品补货 */
export function restockProduct(merchantId: number, skuId: number, body: RestockRequest) {
  return request.post<ApiResult<ProductResponse>>(`/merchants/${merchantId}/products/${skuId}/restock`, body)
}
