package com.example.inventory.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 库存查询/变更响应体。
 */
@Schema(description = "库存信息")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockResponse {

    @Schema(description = "商家 ID", example = "1")
    private Long merchantId;

    @Schema(description = "SKU ID", example = "1")
    private Long skuId;

    @Schema(description = "SKU 名称", example = "Demo SKU")
    private String skuName;

    @Schema(description = "当前库存数量", example = "100")
    private Integer quantity;

    @Schema(description = "单价（CNY）", example = "99.00")
    private BigDecimal unitPrice;

    @Schema(description = "是否为占位数据", example = "false")
    private boolean stub;
}
