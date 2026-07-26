package com.example.order.app.service;

import com.example.order.client.event.OrderPaySettlementEvent;
import com.example.order.domain.model.PurchaseOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * 支付编排器：通过进程内同步领域事件解耦 Order 与 Account / Inventory 的直接调用。
 * <p>
 * 事件在当前线程、当前事务内被监听处理，行为等价于原先的单事务直调。
 * </p>
 */
@Service
@RequiredArgsConstructor
public class PaymentOrchestrator {

    private final ApplicationEventPublisher eventPublisher;

    /**
     * 发布订单支付结算事件，触发钱包扣款/入账与库存扣减。
     *
     * @param order 待结算的待付款订单
     */
    public void settle(PurchaseOrder order) {
        String bizRef = "ORDER:" + order.getId();
        eventPublisher.publishEvent(new OrderPaySettlementEvent(
                order.getId(),
                order.getUserId(),
                order.getMerchantId(),
                order.getSkuId(),
                order.getQuantity(),
                order.getTotalAmount(),
                bizRef));
    }
}
