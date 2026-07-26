package com.example.inventory.app.executor.query;

import com.example.inventory.app.support.SkuSupport;
import com.example.inventory.client.dto.query.GetStockQuantityQry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 查询 SKU 库存数量 QryExe */
@Component
@RequiredArgsConstructor
public class GetStockQuantityQryExe {

    private final SkuSupport skuSupport;

    public int execute(GetStockQuantityQry qry) {
        return skuSupport.resolveQuantity(qry.getMerchantId(), qry.getSkuId());
    }
}
