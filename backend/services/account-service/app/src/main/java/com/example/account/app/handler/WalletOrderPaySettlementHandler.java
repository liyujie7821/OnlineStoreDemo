package com.example.account.app.handler;

import com.example.account.client.api.WalletServiceI;
import com.example.account.client.dto.command.SettleOrderPaymentCmd;
import com.example.order.client.event.OrderPaySettlementEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** 订单支付结算 — 钱包侧事件处理器 */
@Component
@RequiredArgsConstructor
public class WalletOrderPaySettlementHandler {

    private final WalletServiceI walletService;

    @EventListener
    @Order(1)
    public void onOrderPaySettlement(OrderPaySettlementEvent event) {
        walletService.settleOrderPayment(SettleOrderPaymentCmd.builder()
                .userId(event.userId())
                .merchantId(event.merchantId())
                .amount(event.amount())
                .orderId(event.orderId())
                .build());
    }
}
