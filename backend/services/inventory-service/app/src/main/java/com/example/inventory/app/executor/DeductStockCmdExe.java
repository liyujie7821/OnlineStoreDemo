package com.example.inventory.app.executor;

import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import com.example.inventory.app.support.SkuSupport;
import com.example.inventory.app.support.StockLedgerSupport;
import com.example.inventory.client.dto.command.DeductStockCmd;
import com.example.inventory.domain.gateway.MerchantStockGateway;
import com.example.inventory.domain.model.MerchantStock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 扣减库存 CmdExe */
@Component
@RequiredArgsConstructor
public class DeductStockCmdExe {

    private final MerchantStockGateway merchantStockGateway;
    private final SkuSupport skuSupport;
    private final StockLedgerSupport stockLedgerSupport;

    @Transactional(rollbackFor = Exception.class)
    public void execute(DeductStockCmd cmd) {
        String bizRef = cmd.getBizRef();
        if (bizRef != null && stockLedgerSupport.stockLedgerExists(cmd.getMerchantId(), cmd.getSkuId(), bizRef)) {
            return;
        }
        skuSupport.requireSku(cmd.getSkuId(), cmd.getMerchantId());
        MerchantStock stock = merchantStockGateway.find(cmd.getMerchantId(), cmd.getSkuId())
                .orElseThrow(() -> new BizException(ErrorCode.BAD_REQUEST.getCode(), "库存不存在"));
        try {
            stock.deduct(cmd.getQuantity());
        } catch (IllegalStateException ex) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "库存不足");
        }
        merchantStockGateway.save(stock);
        stockLedgerSupport.insertStockLedger(cmd.getMerchantId(), cmd.getSkuId(), -cmd.getQuantity(), stock.getQuantity(), "DEDUCT", bizRef);
    }
}
