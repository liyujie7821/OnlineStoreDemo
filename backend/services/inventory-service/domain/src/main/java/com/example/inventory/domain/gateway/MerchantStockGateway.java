package com.example.inventory.domain.gateway;

import com.example.inventory.domain.model.MerchantStock;

import java.util.Optional;

/**
 * 商家库存仓储网关接口。
 * <p>
 * 定义商家 SKU 库存的持久化查询与保存能力，由基础设施层实现。
 * </p>
 */
public interface MerchantStockGateway {

    /**
     * 根据商家 ID 与 SKU ID 查询库存。
     *
     * @param merchantId 商家 ID
     * @param skuId      SKU ID
     * @return 库存聚合根，不存在时返回空
     */
    Optional<MerchantStock> find(Long merchantId, Long skuId);

    /**
     * 保存（新增或更新）商家库存。
     *
     * @param stock 待保存的库存聚合根
     */
    void save(MerchantStock stock);
}
