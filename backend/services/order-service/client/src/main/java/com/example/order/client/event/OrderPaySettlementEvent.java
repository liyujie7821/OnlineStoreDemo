package com.example.order.client.event;

import java.math.BigDecimal;

/**
 * 订单支付结算集成事件（进程内同步发布）。
 * <p>
 * 由 Order BC 在支付流程中发布，Account / Inventory BC 各自监听并执行扣款、入账、减库存。
 * 发布方与监听方处于同一本地事务，保证强一致。
 * </p>
 *
 * @param orderId    订单 ID
 * @param userId     付款用户 ID
 * @param merchantId 收款商家 ID
 * @param skuId      商品 SKU ID
 * @param quantity   购买数量
 * @param amount     结算金额
 * @param bizRef     业务幂等键，如 {@code ORDER:10}
 */
public record OrderPaySettlementEvent(
        Long orderId,
        Long userId,
        Long merchantId,
        Long skuId,
        int quantity,
        BigDecimal amount,
        String bizRef) {
}
