package com.example.account.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 商家钱包查询响应体。
 */
@Schema(description = "商家钱包信息")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantWalletResponse {

    @Schema(description = "商家 ID", example = "1")
    private Long merchantId;

    @Schema(description = "当前余额", example = "500.00")
    private BigDecimal balance;

    @Schema(description = "币种", example = "CNY")
    private String currency;

    @Schema(description = "是否为占位数据", example = "false")
    private boolean stub;
}
