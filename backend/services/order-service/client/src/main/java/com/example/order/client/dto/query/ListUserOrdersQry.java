package com.example.order.client.dto.query;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 查询用户订单列表。
 */
@Schema(description = "查询用户订单列表")
@Data
public class ListUserOrdersQry {

    @Schema(description = "用户 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long userId;
}
