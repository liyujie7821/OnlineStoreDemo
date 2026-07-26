package com.example.account.domain.model;

import lombok.Getter;

/**
 * 聚合根：用户预存账户。
 * <p>
 * 管理用户钱包余额，支持充值与扣款操作。
 * </p>
 */
@Getter
public class UserAccount {

    /** 用户 ID，账户归属标识 */
    private final Long userId;

    /** 当前账户余额 */
    private Money balance;

    /**
     * 构造用户账户。
     *
     * @param userId  用户 ID
     * @param balance 初始余额
     */
    public UserAccount(Long userId, Money balance) {
        this.userId = userId;
        this.balance = balance;
    }

    /** 充值：将指定金额累加到当前余额。 */
    public void recharge(Money amount) {
        this.balance = balance.add(amount);
    }

    /**
     * 扣款：从当前余额中扣除指定金额。
     *
     * @throws IllegalStateException 余额不足时抛出
     */
    public void debit(Money amount) {
        if (balance.getAmount().compareTo(amount.getAmount()) < 0) {
            throw new IllegalStateException("insufficient balance");
        }
        this.balance = balance.subtract(amount);
    }
}
