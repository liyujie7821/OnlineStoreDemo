package com.example.inventory.client.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/** 上架新商品命令 */
@Schema(description = "上架新商品命令")
@Data
public class CreateProductCmd {

    @Schema(description = "商家 ID（由 Adapter 从路径注入）", example = "1")
    private Long merchantId;

    @NotBlank
    private String name;

    @NotNull
    @Min(0)
    private BigDecimal price;

    @NotNull
    @Min(0)
    private Integer initialQuantity;
}
