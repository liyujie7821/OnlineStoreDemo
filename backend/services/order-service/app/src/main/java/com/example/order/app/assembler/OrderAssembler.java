package com.example.order.app.assembler;

import com.example.order.client.dto.OrderResponse;
import com.example.order.domain.model.PurchaseOrder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 订单领域对象与 Client DTO 转换器。
 */
@Component
public class OrderAssembler {

    @Value("${order.payment.timeout-minutes:10}")
    private int paymentTimeoutMinutes;

    /**
     * 将采购订单聚合根转为响应 DTO。
     *
     * @param order 采购订单
     * @param stub  是否为占位数据
     */
    public OrderResponse toResponse(PurchaseOrder order, boolean stub) {
        LocalDateTime expireAt = null;
        if (order.isPending() && order.getCreateTime() != null) {
            expireAt = order.getCreateTime().plusMinutes(paymentTimeoutMinutes);
        }
        return OrderResponse.builder()
                .orderId(order.getId())
                .userId(order.getUserId())
                .merchantId(order.getMerchantId())
                .skuId(order.getSkuId())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .stub(stub)
                .createTime(order.getCreateTime())
                .expireAt(expireAt)
                .build();
    }

    /** 判断待付款订单是否已超时 */
    public boolean isExpired(PurchaseOrder order) {
        if (order.getCreateTime() == null) {
            return false;
        }
        return !order.getCreateTime().plusMinutes(paymentTimeoutMinutes).isAfter(LocalDateTime.now());
    }
}
