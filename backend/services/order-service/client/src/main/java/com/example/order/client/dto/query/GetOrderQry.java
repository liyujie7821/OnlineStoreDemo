package com.example.order.client.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 查询单个订单。
 */
@Schema(description = "查询订单")
@Data
public class GetOrderQry {

    @Schema(description = "订单 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long orderId;
}
