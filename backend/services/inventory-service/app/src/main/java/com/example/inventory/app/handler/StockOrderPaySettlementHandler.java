package com.example.inventory.app.handler;

import com.example.inventory.client.api.StockServiceI;
import com.example.inventory.client.dto.command.DeductStockCmd;
import com.example.order.client.event.OrderPaySettlementEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** 订单支付结算 — 库存侧事件处理器 */
@Component
@RequiredArgsConstructor
public class StockOrderPaySettlementHandler {

    private final StockServiceI stockService;

    @EventListener
    @Order(2)
    public void onOrderPaySettlement(OrderPaySettlementEvent event) {
        stockService.deductStock(DeductStockCmd.builder()
                .merchantId(event.merchantId())
                .skuId(event.skuId())
                .quantity(event.quantity())
                .bizRef(event.bizRef())
                .build());
    }
}
