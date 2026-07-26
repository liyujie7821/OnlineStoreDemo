package com.example.order.domain.model;

/**
 * 订单状态流转事件。
 * <p>
 * 扩展发货、确认收货等能力时，在此追加事件并在状态机配置中注册转换。
 * </p>
 */
public enum OrderEvent {

    /** 用户付款 */
    PAY,

    /** 取消订单（超时或主动取消） */
    CANCEL

    // 预留扩展示例：
    // SHIP,           // 商家发货
    // CONFIRM_RECEIPT // 用户确认收货
}
