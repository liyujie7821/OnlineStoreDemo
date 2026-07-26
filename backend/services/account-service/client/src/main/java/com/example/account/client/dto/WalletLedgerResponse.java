package com.example.account.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包流水响应体。
 */
@Schema(description = "钱包流水记录")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletLedgerResponse {

    @Schema(description = "流水 ID", example = "1")
    private Long ledgerId;

    @Schema(description = "归属类型：USER / MERCHANT", example = "USER")
    private String ownerType;

    @Schema(description = "归属主体 ID", example = "1")
    private Long ownerId;

    @Schema(description = "变动类型：RECHARGE / DEBIT / CREDIT", example = "DEBIT")
    private String changeType;

    @Schema(description = "变动金额（扣款为负）", example = "-99.00")
    private BigDecimal amount;

    @Schema(description = "变动后余额", example = "901.00")
    private BigDecimal balanceAfter;

    @Schema(description = "币种", example = "CNY")
    private String currency;

    @Schema(description = "关联业务单号", example = "ORDER:10")
    private String bizRef;

    @Schema(description = "备注", example = "订单支付")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
