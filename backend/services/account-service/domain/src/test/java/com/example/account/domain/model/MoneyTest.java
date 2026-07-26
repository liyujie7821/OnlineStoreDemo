package com.example.account.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link Money} 值对象单元测试。
 */
class MoneyTest {

    /** 同币种金额相加 */
    @Test
    void add_sameCurrency() {
        Money result = Money.cny(new BigDecimal("10.00")).add(Money.cny(new BigDecimal("5.50")));
        assertEquals(new BigDecimal("15.50"), result.getAmount());
        assertEquals("CNY", result.getCurrency());
    }

    /** 同币种金额相减 */
    @Test
    void subtract_sameCurrency() {
        Money result = Money.cny(new BigDecimal("10.00")).subtract(Money.cny(new BigDecimal("3.00")));
        assertEquals(new BigDecimal("7.00"), result.getAmount());
    }

    /** 不同币种相加应拒绝 */
    @Test
    void add_differentCurrency_throws() {
        Money cny = Money.cny(BigDecimal.ONE);
        Money usd = new Money(BigDecimal.ONE, "USD");
        assertThrows(IllegalArgumentException.class, () -> cny.add(usd));
    }
}
