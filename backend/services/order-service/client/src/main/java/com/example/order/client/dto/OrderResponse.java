package com.example.order.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单查询/创建响应 DTO。
 */
@Schema(description = "订单信息")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    @Schema(description = "订单 ID", example = "1")
    private Long orderId;

    @Schema(description = "用户 ID", example = "1")
    private Long userId;

    @Schema(description = "商户 ID", example = "1")
    private Long merchantId;

    @Schema(description = "商品 SKU ID", example = "1")
    private Long skuId;

    @Schema(description = "购买数量", example = "1")
    private Integer quantity;

    @Schema(description = "订单总金额", example = "99.00")
    private BigDecimal totalAmount;

    @Schema(description = "订单状态：PENDING 待付款 / PAID 已支付 / CANCELLED 已取消", example = "PENDING")
    private String status;

    @Schema(description = "是否为占位数据", example = "false")
    private boolean stub;

    @Schema(description = "下单时间", example = "2026-07-25T18:00:00")
    private LocalDateTime createTime;

    @Schema(description = "付款截止时间（仅待付款订单有效）", example = "2026-07-25T18:10:00")
    private LocalDateTime expireAt;
}
