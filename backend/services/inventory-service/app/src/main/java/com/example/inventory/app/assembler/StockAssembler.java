package com.example.inventory.app.assembler;

import com.example.inventory.client.dto.ProductResponse;
import com.example.inventory.client.dto.StockResponse;
import com.example.inventory.infrastructure.po.SkuPO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** 库存 Client DTO 组装器 */
@Component
public class StockAssembler {

    public static final String STATUS_ON_SALE = "ON_SALE";

    public ProductResponse toProductResponse(SkuPO sku, int quantity) {
        return ProductResponse.builder()
                .skuId(sku.getId())
                .merchantId(sku.getMerchantId())
                .name(sku.getName())
                .price(sku.getPrice())
                .quantity(quantity)
                .status(sku.getStatus())
                .build();
    }

    public StockResponse toStockResponse(Long merchantId, Long skuId, SkuPO sku, int quantity, boolean stub) {
        return StockResponse.builder()
                .merchantId(merchantId)
                .skuId(skuId)
                .skuName(sku != null ? sku.getName() : null)
                .quantity(quantity)
                .unitPrice(sku != null ? sku.getPrice() : BigDecimal.ZERO)
                .stub(stub)
                .build();
    }
}
