package com.example.order.domain.model;

import com.example.order.domain.statemachine.OrderStateMachine;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 聚合根：购买订单。
 * <p>
 * 状态流转由 COLA StateMachine 统一管理，便于后续扩展发货、收货等状态。
 * </p>
 */
@Getter
public class PurchaseOrder {

    private Long id;
    private final Long userId;
    private final Long merchantId;
    private final Long skuId;
    private final int quantity;
    private final BigDecimal totalAmount;
    private OrderStatus status;
    private LocalDateTime createTime;
    /** 乐观锁版本号，新建订单前为 null */
    private Integer version;

    public PurchaseOrder(Long userId, Long merchantId, Long skuId, int quantity, BigDecimal totalAmount) {
        this.userId = userId;
        this.merchantId = merchantId;
        this.skuId = skuId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = OrderStatus.PENDING;
        this.createTime = LocalDateTime.now();
    }

    /** 从持久化重建 */
    public PurchaseOrder(Long id, Long userId, Long merchantId, Long skuId, int quantity,
                         BigDecimal totalAmount, OrderStatus status, LocalDateTime createTime) {
        this(id, userId, merchantId, skuId, quantity, totalAmount, status, createTime, null);
    }

    /** 从持久化重建（含乐观锁版本） */
    public PurchaseOrder(Long id, Long userId, Long merchantId, Long skuId, int quantity,
                         BigDecimal totalAmount, OrderStatus status, LocalDateTime createTime, Integer version) {
        this.id = id;
        this.userId = userId;
        this.merchantId = merchantId;
        this.skuId = skuId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createTime = createTime;
        this.version = version;
    }

    public void assignId(Long id) {
        this.id = id;
    }

    public void assignCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /** 持久化后回填乐观锁版本 */
    public void assignVersion(Integer version) {
        this.version = version;
    }

    /** 供 COLA 状态机 Action 写入新状态 */
    public void applyStatus(OrderStatus status) {
        this.status = status;
    }

    /** 付款：PENDING → PAID */
    public void pay() {
        OrderStateMachine.fire(this.status, OrderEvent.PAY, this);
    }

    /** 取消：PENDING → CANCELLED */
    public void cancel() {
        OrderStateMachine.fire(this.status, OrderEvent.CANCEL, this);
    }

    public boolean isPending() {
        return this.status == OrderStatus.PENDING;
    }
}
