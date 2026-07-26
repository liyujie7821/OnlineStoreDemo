package com.example.order.domain.statemachine;

import com.alibaba.cola.statemachine.StateMachine;
import com.alibaba.cola.statemachine.StateMachineFactory;
import com.example.order.domain.model.OrderEvent;
import com.example.order.domain.model.OrderStatus;
import com.example.order.domain.model.PurchaseOrder;

/**
 * 采购订单状态机门面（COLA StateMachine 无状态单例）。
 */
public final class OrderStateMachine {

    public static final String MACHINE_ID = "purchaseOrderStateMachine";

    static {
        OrderStateMachineConfig.register();
    }

    private OrderStateMachine() {
    }

    /**
     * 触发状态流转，并在 Action 中同步更新聚合根状态。
     *
     * @return 流转后的目标状态
     */
    public static OrderStatus fire(OrderStatus source, OrderEvent event, PurchaseOrder order) {
        StateMachine<OrderStatus, OrderEvent, PurchaseOrder> machine =
                StateMachineFactory.get(MACHINE_ID);
        return machine.fireEvent(source, event, order);
    }

    /** 是否允许在当前状态下触发指定事件 */
    public static boolean canFire(OrderStatus source, OrderEvent event) {
        return StateMachineFactory.get(MACHINE_ID).verify(source, event);
    }
}
