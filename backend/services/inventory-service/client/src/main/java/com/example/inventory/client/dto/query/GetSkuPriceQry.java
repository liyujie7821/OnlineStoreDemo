package com.example.inventory.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 查询 SKU 单价 */
@Data
public class GetSkuPriceQry {
    @NotNull
    private Long merchantId;
    @NotNull
    private Long skuId;
}
