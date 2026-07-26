package com.example.account.client.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户充值命令。
 */
@Schema(description = "用户充值命令")
@Data
public class RechargeCmd {

    @Schema(description = "用户 ID（由 Adapter 从路径注入）", example = "1")
    private Long userId;

    @Schema(description = "充值金额（CNY）", example = "100.00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    @DecimalMin(value = "0.01", message = "充值金额必须大于 0")
    private BigDecimal amount;

    @Schema(description = "币种", example = "CNY", defaultValue = "CNY")
    private String currency = "CNY";

    @Schema(description = "幂等键（HTTP Header 注入，可选）")
    private String idempotencyKey;
}
