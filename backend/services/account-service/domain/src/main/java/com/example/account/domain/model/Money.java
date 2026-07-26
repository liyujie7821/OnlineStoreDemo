package com.example.account.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * 值对象：金额。
 * <p>
 * 封装金额数值与币种，提供同币种下的加减运算。
 * </p>
 */
@Getter
public class Money {

    /** 金额数值 */
    private final BigDecimal amount;

    /** 币种代码，如 CNY */
    private final String currency;

    /**
     * 构造指定币种与金额的金额对象。
     *
     * @param amount   金额数值，不可为空
     * @param currency 币种代码，不可为空
     */
    public Money(BigDecimal amount, String currency) {
        this.amount = Objects.requireNonNull(amount, "amount");
        this.currency = Objects.requireNonNull(currency, "currency");
    }

    /**
     * 创建人民币（CNY）金额对象。
     *
     * @param amount 金额数值
     * @return 人民币金额对象
     */
    public static Money cny(BigDecimal amount) {
        return new Money(amount, "CNY");
    }

    /**
     * 与另一金额相加，要求币种一致。
     *
     * @param other 被加金额
     * @return 相加后的新金额对象
     */
    public Money add(Money other) {
        assertSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    /**
     * 减去另一金额，要求币种一致。
     *
     * @param other 被减金额
     * @return 相减后的新金额对象
     */
    public Money subtract(Money other) {
        assertSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    /**
     * 校验两笔金额的币种是否一致。
     *
     * @param other 待比较的金额对象
     * @throws IllegalArgumentException 币种不一致时抛出
     */
    private void assertSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("currency mismatch");
        }
    }
}
