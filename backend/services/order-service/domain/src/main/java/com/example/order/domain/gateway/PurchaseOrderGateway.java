package com.example.order.domain.gateway;

import com.example.order.domain.model.PurchaseOrder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 采购订单领域网关接口。
 */
public interface PurchaseOrderGateway {

    void save(PurchaseOrder order);

    void update(PurchaseOrder order);

    Optional<PurchaseOrder> findById(Long orderId);

    List<PurchaseOrder> findByUserId(Long userId);

    /** 查询创建时间早于 deadline 且仍为待付款的订单 */
    List<PurchaseOrder> findPendingCreatedBefore(LocalDateTime deadline);
}
