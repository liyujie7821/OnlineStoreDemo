package com.example.settlement.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 日结算查询/执行响应 DTO。
 */
@Schema(description = "日结算结果")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettlementResponse {

    @Schema(description = "商户 ID", example = "1")
    private Long merchantId;

    @Schema(description = "结算日期", example = "2026-07-24")
    private LocalDate settlementDate;

    @Schema(description = "当日已支付订单销售总额", example = "990.00")
    private BigDecimal soldAmount;

    @Schema(description = "结算时商户账户余额", example = "990.00")
    private BigDecimal accountBalance;

    @Schema(description = "销售额与余额是否一致", example = "true")
    private boolean matched;

    @Schema(description = "结算状态", example = "MATCHED")
    private String status;

    @Schema(description = "是否为占位数据（尚未执行结算）", example = "false")
    private boolean stub;
}
