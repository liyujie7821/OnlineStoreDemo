package com.example.inventory.client.dto.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

/** 扣减库存命令 */
@Data
@Builder
public class DeductStockCmd {

    @NotNull
    private Long merchantId;

    @NotNull
    private Long skuId;

    @NotNull
    @Min(1)
    private Integer quantity;

    /** 业务幂等键，如 ORDER:10 */
    private String bizRef;
}
