package com.example.inventory.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 商品（SKU + 库存）展示 DTO。
 */
@Schema(description = "商品信息")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    @Schema(description = "商品 SKU ID", example = "1")
    private Long skuId;

    @Schema(description = "所属商家 ID", example = "1")
    private Long merchantId;

    @Schema(description = "商品名称", example = "Demo SKU")
    private String name;

    @Schema(description = "单价（CNY）", example = "99.00")
    private BigDecimal price;

    @Schema(description = "当前库存", example = "100")
    private Integer quantity;

    @Schema(description = "商品状态", example = "ON_SALE")
    private String status;
}
