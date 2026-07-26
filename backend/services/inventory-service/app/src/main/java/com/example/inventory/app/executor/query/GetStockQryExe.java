package com.example.inventory.app.executor.query;

import com.example.inventory.app.assembler.StockAssembler;
import com.example.inventory.client.dto.StockResponse;
import com.example.inventory.client.dto.query.GetStockQry;
import com.example.inventory.domain.gateway.MerchantStockGateway;
import com.example.inventory.infrastructure.mapper.SkuMapper;
import com.example.inventory.infrastructure.po.SkuPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 查询 SKU 库存 QryExe */
@Component
@RequiredArgsConstructor
public class GetStockQryExe {

    private final MerchantStockGateway merchantStockGateway;
    private final SkuMapper skuMapper;
    private final StockAssembler stockAssembler;

    public StockResponse execute(GetStockQry qry) {
        SkuPO sku = skuMapper.selectById(qry.getSkuId());
        return merchantStockGateway.find(qry.getMerchantId(), qry.getSkuId())
                .map(s -> stockAssembler.toStockResponse(qry.getMerchantId(), qry.getSkuId(), sku, s.getQuantity(), false))
                .orElse(stockAssembler.toStockResponse(qry.getMerchantId(), qry.getSkuId(), sku, 0, true));
    }
}
