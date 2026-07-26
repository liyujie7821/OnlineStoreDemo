package com.example.account.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 用户钱包查询/充值响应体。
 */
@Schema(description = "用户钱包信息")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletResponse {

    @Schema(description = "用户 ID", example = "1")
    private Long userId;

    @Schema(description = "当前余额", example = "1000.00")
    private BigDecimal balance;

    @Schema(description = "币种", example = "CNY")
    private String currency;

    @Schema(description = "是否为占位数据（账户尚未创建）", example = "false")
    private boolean stub;
}
