package com.example.inventory.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 查询 SKU 库存数量 */
@Data
public class GetStockQuantityQry {
    @NotNull
    private Long merchantId;
    @NotNull
    private Long skuId;
}
