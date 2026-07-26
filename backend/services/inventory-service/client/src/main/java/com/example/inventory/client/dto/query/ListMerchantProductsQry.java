package com.example.inventory.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 查询商家商品列表 */
@Data
public class ListMerchantProductsQry {
    @NotNull
    private Long merchantId;
}
