package com.example.order.client.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建订单命令。
 */
@Schema(description = "创建订单命令")
@Data
public class CreateOrderCmd {

    @Schema(description = "下单用户 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long userId;

    @Schema(description = "商户 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long merchantId;

    @Schema(description = "商品 SKU ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long skuId;

    @Schema(description = "购买数量", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    @Min(1)
    private Integer quantity;
}
