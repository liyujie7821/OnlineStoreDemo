package com.example.inventory.app.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.common.core.persistence.VersionedPersistence;
import com.example.inventory.infrastructure.mapper.StockLedgerMapper;
import com.example.inventory.infrastructure.po.StockLedgerPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 库存流水支持组件 */
@Component
@RequiredArgsConstructor
public class StockLedgerSupport {

    private final StockLedgerMapper stockLedgerMapper;

    public boolean stockLedgerExists(Long merchantId, Long skuId, String bizRef) {
        Long count = stockLedgerMapper.selectCount(
                Wrappers.<StockLedgerPO>lambdaQuery()
                        .eq(StockLedgerPO::getMerchantId, merchantId)
                        .eq(StockLedgerPO::getSkuId, skuId)
                        .eq(StockLedgerPO::getBizRef, bizRef));
        return count != null && count > 0;
    }

    public void insertStockLedger(Long merchantId, Long skuId, int delta, int quantityAfter, String reason, String bizRef) {
        StockLedgerPO po = new StockLedgerPO();
        po.setMerchantId(merchantId);
        po.setSkuId(skuId);
        po.setDelta(delta);
        po.setQuantityAfter(quantityAfter);
        po.setReason(reason);
        po.setBizRef(bizRef);
        try {
            stockLedgerMapper.insert(po);
        } catch (Exception ex) {
            if (bizRef != null && VersionedPersistence.isDuplicateKey(ex)) {
                return;
            }
            throw ex;
        }
    }
}
