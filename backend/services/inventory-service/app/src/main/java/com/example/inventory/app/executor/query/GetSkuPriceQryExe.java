package com.example.inventory.app.executor.query;

import com.example.inventory.app.support.SkuSupport;
import com.example.inventory.client.dto.query.GetSkuPriceQry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** 查询 SKU 单价 QryExe */
@Component
@RequiredArgsConstructor
public class GetSkuPriceQryExe {

    private final SkuSupport skuSupport;

    public BigDecimal execute(GetSkuPriceQry qry) {
        return skuSupport.requireSku(qry.getSkuId(), qry.getMerchantId()).getPrice();
    }
}
