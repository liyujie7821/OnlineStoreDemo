package com.example.inventory.domain.model;

import lombok.Getter;

/**
 * 聚合根：商家 SKU 库存。
 * <p>
 * 管理指定商家下某一 SKU 的可售数量，支持入库与出库操作。
 * </p>
 */
@Getter
public class MerchantStock {

    /** 商家 ID */
    private final Long merchantId;

    /** SKU ID */
    private final Long skuId;

    /** 当前库存数量 */
    private int quantity;

    /** 乐观锁版本号，首次创建前为 null */
    private Integer version;

    /**
     * 构造商家库存聚合根。
     *
     * @param merchantId 商家 ID
     * @param skuId      SKU ID
     * @param quantity   初始库存数量
     */
    public MerchantStock(Long merchantId, Long skuId, int quantity) {
        this(merchantId, skuId, quantity, null);
    }

    /**
     * 从持久化重建商家库存。
     */
    public MerchantStock(Long merchantId, Long skuId, int quantity, Integer version) {
        this.merchantId = merchantId;
        this.skuId = skuId;
        this.quantity = quantity;
        this.version = version;
    }

    /**
     * 入库：增加指定数量的库存。
     *
     * @param delta 入库数量，必须为正数
     * @throws IllegalArgumentException delta 非正数时抛出
     */
    public void add(int delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("delta must be positive");
        }
        this.quantity += delta;
    }

    /**
     * 出库：扣减指定数量的库存。
     *
     * @param delta 出库数量，必须为正数
     * @throws IllegalArgumentException delta 非正数时抛出
     * @throws IllegalStateException    库存不足时抛出
     */
    public void deduct(int delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("delta must be positive");
        }
        if (quantity < delta) {
            throw new IllegalStateException("insufficient stock");
        }
        this.quantity -= delta;
    }
}
