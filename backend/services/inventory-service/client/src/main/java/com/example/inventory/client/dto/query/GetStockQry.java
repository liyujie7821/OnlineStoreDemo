package com.example.inventory.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 查询 SKU 库存 */
@Data
public class GetStockQry {
    @NotNull
    private Long merchantId;
    @NotNull
    private Long skuId;
}
