package com.example.account.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link UserAccount} 聚合根单元测试。
 */
class UserAccountTest {

    /** 充值应增加余额 */
    @Test
    void recharge_increasesBalance() {
        UserAccount account = new UserAccount(1L, Money.cny(new BigDecimal("100.00")));
        account.recharge(Money.cny(new BigDecimal("50.00")));
        assertEquals(new BigDecimal("150.00"), account.getBalance().getAmount());
    }

    /** 扣款应减少余额 */
    @Test
    void debit_decreasesBalance() {
        UserAccount account = new UserAccount(1L, Money.cny(new BigDecimal("100.00")));
        account.debit(Money.cny(new BigDecimal("30.00")));
        assertEquals(new BigDecimal("70.00"), account.getBalance().getAmount());
    }

    /** 余额不足时扣款应抛出异常 */
    @Test
    void debit_whenInsufficientBalance_throws() {
        UserAccount account = new UserAccount(1L, Money.cny(new BigDecimal("10.00")));
        assertThrows(IllegalStateException.class, () -> account.debit(Money.cny(new BigDecimal("99.00"))));
    }
}
