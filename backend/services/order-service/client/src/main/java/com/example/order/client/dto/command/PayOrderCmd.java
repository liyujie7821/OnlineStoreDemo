package com.example.order.client.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 支付订单命令。
 */
@Schema(description = "支付订单命令")
@Data
public class PayOrderCmd {

    @Schema(description = "订单 ID（由 Adapter 从路径注入）", example = "1")
    private Long orderId;

    @Schema(description = "付款用户 ID，须与订单所属用户一致", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long userId;
}
