package com.example.inventory.app.executor.query;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.inventory.app.assembler.StockAssembler;
import com.example.inventory.app.support.SkuSupport;
import com.example.inventory.client.dto.ProductResponse;
import com.example.inventory.infrastructure.mapper.SkuMapper;
import com.example.inventory.infrastructure.po.SkuPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/** 查询在售商品 catalog QryExe */
@Component
@RequiredArgsConstructor
public class ListCatalogQryExe {

    private final SkuMapper skuMapper;
    private final SkuSupport skuSupport;
    private final StockAssembler stockAssembler;

    public List<ProductResponse> execute() {
        List<SkuPO> skus = skuMapper.selectList(
                Wrappers.<SkuPO>lambdaQuery().eq(SkuPO::getStatus, StockAssembler.STATUS_ON_SALE));
        return skus.stream()
                .map(sku -> stockAssembler.toProductResponse(sku, skuSupport.resolveQuantity(sku.getMerchantId(), sku.getId())))
                .toList();
    }
}
