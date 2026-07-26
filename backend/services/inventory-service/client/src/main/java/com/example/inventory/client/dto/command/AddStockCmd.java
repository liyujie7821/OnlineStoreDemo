package com.example.inventory.client.dto.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

/** 增加库存命令 */
@Data
@Builder
public class AddStockCmd {

    /** 由 Adapter 从路径注入 */
    private Long merchantId;

    @NotNull
    private Long skuId;

    @NotNull
    @Min(1)
    private Integer quantity;
}
