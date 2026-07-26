package com.example.account.domain.model;

import lombok.Getter;

/**
 * 聚合根：商家账户。
 * <p>
 * 管理商家收款余额，支持入账操作。
 * </p>
 */
@Getter
public class MerchantAccount {

    /** 商家 ID，账户归属标识 */
    private final Long merchantId;

    /** 当前账户余额 */
    private Money balance;

    /**
     * 构造商家账户。
     *
     * @param merchantId 商家 ID
     * @param balance    初始余额
     */
    public MerchantAccount(Long merchantId, Money balance) {
        this.merchantId = merchantId;
        this.balance = balance;
    }

    /** 入账：将指定金额累加到当前余额。 */
    public void credit(Money amount) {
        this.balance = balance.add(amount);
    }
}
