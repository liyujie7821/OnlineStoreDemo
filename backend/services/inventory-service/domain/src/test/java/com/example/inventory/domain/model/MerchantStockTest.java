package com.example.inventory.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link MerchantStock} 聚合根单元测试。
 */
class MerchantStockTest {

    /** 入库应增加库存数量 */
    @Test
    void add_increasesQuantity() {
        MerchantStock stock = new MerchantStock(1L, 1L, 10);
        stock.add(5);
        assertEquals(15, stock.getQuantity());
    }

    /** 出库应减少库存数量 */
    @Test
    void deduct_decreasesQuantity() {
        MerchantStock stock = new MerchantStock(1L, 1L, 10);
        stock.deduct(3);
        assertEquals(7, stock.getQuantity());
    }

    /** 库存不足时出库应抛出异常 */
    @Test
    void deduct_whenInsufficientStock_throws() {
        MerchantStock stock = new MerchantStock(1L, 1L, 2);
        assertThrows(IllegalStateException.class, () -> stock.deduct(5));
    }

    /** 入库数量非正数应拒绝 */
    @Test
    void add_nonPositiveDelta_throws() {
        MerchantStock stock = new MerchantStock(1L, 1L, 10);
        assertThrows(IllegalArgumentException.class, () -> stock.add(0));
    }
}
