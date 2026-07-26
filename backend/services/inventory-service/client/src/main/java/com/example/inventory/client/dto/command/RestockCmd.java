package com.example.inventory.client.dto.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 商品补货命令 */
@Data
public class RestockCmd {

    /** 由 Adapter 从路径注入 */
    private Long merchantId;

    /** 由 Adapter 从路径注入 */
    private Long skuId;

    @NotNull
    @Min(1)
    private Integer quantity;
}
