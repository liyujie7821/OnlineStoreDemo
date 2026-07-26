package com.example.account.client.dto.command;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单支付结算命令（用户扣款 + 商家入账）。
 */
@Data
@Builder
public class SettleOrderPaymentCmd {

    @NotNull
    private Long userId;

    @NotNull
    private Long merchantId;

    @NotNull
    private BigDecimal amount;

    @NotNull
    private Long orderId;
}
