package com.example.account.client.api;

import com.example.account.client.dto.WalletResponse;
import com.example.account.client.dto.command.RechargeCmd;
import com.example.account.client.dto.command.SettleOrderPaymentCmd;

/**
 * 钱包写操作服务接口（COLA Client API）。
 */
public interface WalletServiceI {

    /** 用户充值（支持幂等键） */
    WalletResponse recharge(RechargeCmd cmd);

    /** 订单支付结算：用户扣款 + 商家入账 */
    void settleOrderPayment(SettleOrderPaymentCmd cmd);
}
