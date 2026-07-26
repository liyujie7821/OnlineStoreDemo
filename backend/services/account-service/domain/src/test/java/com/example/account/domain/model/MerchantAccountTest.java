package com.example.account.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link MerchantAccount} 聚合根单元测试。
 */
class MerchantAccountTest {

    /** 入账应增加商家余额 */
    @Test
    void credit_increasesBalance() {
        MerchantAccount account = new MerchantAccount(1L, Money.cny(BigDecimal.ZERO));
        account.credit(Money.cny(new BigDecimal("99.00")));
        assertEquals(new BigDecimal("99.00"), account.getBalance().getAmount());
    }
}
