package com.example.order.domain.model;

/**
 * 订单状态。
 * <p>
 * 新增状态（如 {@code SHIPPED}、{@code COMPLETED}）时，在 {@link com.example.order.domain.statemachine.OrderStateMachineConfig} 中补充流转规则即可。
 * </p>
 */
public enum OrderStatus {

    /** 待付款 */
    PENDING,

    /** 已支付（后续可流转至已发货等状态） */
    PAID,

    /** 已取消（含超时未付款） */
    CANCELLED
}
