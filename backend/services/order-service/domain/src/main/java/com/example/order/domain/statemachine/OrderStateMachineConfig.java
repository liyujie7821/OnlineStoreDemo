package com.example.order.domain.statemachine;

import com.alibaba.cola.statemachine.Action;
import com.alibaba.cola.statemachine.builder.StateMachineBuilder;
import com.alibaba.cola.statemachine.builder.StateMachineBuilderFactory;
import com.example.order.domain.model.OrderEvent;
import com.example.order.domain.model.OrderStatus;
import com.example.order.domain.model.PurchaseOrder;

/**
 * 采购订单 COLA 状态机配置。
 * <p>
 * 集中定义「状态 × 事件 → 目标状态」规则。后续增加发货等功能示例：
 * <pre>
 * builder.externalTransition()
 *     .from(OrderStatus.PAID)
 *     .to(OrderStatus.SHIPPED)
 *     .on(OrderEvent.SHIP)
 *     .when(ctx -> true)
 *     .perform(updateStatus());
 * </pre>
 * </p>
 */
public final class OrderStateMachineConfig {

    private OrderStateMachineConfig() {
    }

    static void register() {
        StateMachineBuilder<OrderStatus, OrderEvent, PurchaseOrder> builder =
                StateMachineBuilderFactory.create();

        builder.externalTransition()
                .from(OrderStatus.PENDING)
                .to(OrderStatus.PAID)
                .on(OrderEvent.PAY)
                .when(ctx -> true)
                .perform(updateStatus());

        builder.externalTransition()
                .from(OrderStatus.PENDING)
                .to(OrderStatus.CANCELLED)
                .on(OrderEvent.CANCEL)
                .when(ctx -> true)
                .perform(updateStatus());

        builder.setFailCallback((sourceState, event, context) -> {
            throw new IllegalStateException(
                    "订单状态 " + sourceState + " 不支持事件 " + event);
        });

        builder.build(OrderStateMachine.MACHINE_ID);
    }

    private static Action<OrderStatus, OrderEvent, PurchaseOrder> updateStatus() {
        return (from, to, event, order) -> order.applyStatus(to);
    }
}
