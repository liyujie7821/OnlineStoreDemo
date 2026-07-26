package com.example.order.domain.statemachine;

import com.example.order.domain.model.OrderEvent;
import com.example.order.domain.model.OrderStatus;
import com.example.order.domain.model.PurchaseOrder;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 采购订单 COLA 状态机单元测试。
 * <p>
 * 验证待付款 → 已支付 / 已取消等合法流转，以及非法流转拦截。
 * </p>
 */
class OrderStateMachineTest {

    /** 待付款 + 支付事件 → 已支付 */
    @Test
    void pendingPayToPaid() {
        PurchaseOrder order = newOrder();
        OrderStateMachine.fire(OrderStatus.PENDING, OrderEvent.PAY, order);
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    /** 待付款 + 取消事件 → 已取消 */
    @Test
    void pendingCancelToCancelled() {
        PurchaseOrder order = newOrder();
        OrderStateMachine.fire(OrderStatus.PENDING, OrderEvent.CANCEL, order);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    /** 已支付订单不可再取消 */
    @Test
    void paidCannotCancel() {
        PurchaseOrder order = newOrder();
        order.pay();
        assertThrows(IllegalStateException.class, order::cancel);
    }

    /** 校验合法/非法状态与事件组合 */
    @Test
    void verifyTransitions() {
        assertTrue(OrderStateMachine.canFire(OrderStatus.PENDING, OrderEvent.PAY));
        assertTrue(OrderStateMachine.canFire(OrderStatus.PENDING, OrderEvent.CANCEL));
        assertFalse(OrderStateMachine.canFire(OrderStatus.PAID, OrderEvent.PAY));
        assertFalse(OrderStateMachine.canFire(OrderStatus.CANCELLED, OrderEvent.CANCEL));
    }

    /** 构造测试用待付款订单 */
    private PurchaseOrder newOrder() {
        return new PurchaseOrder(1L, 1L, 1L, 1, BigDecimal.TEN);
    }
}
