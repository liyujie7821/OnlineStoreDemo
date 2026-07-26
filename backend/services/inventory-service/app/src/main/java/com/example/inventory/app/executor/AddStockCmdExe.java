package com.example.inventory.app.executor;

import com.example.inventory.app.assembler.StockAssembler;
import com.example.inventory.app.support.SkuSupport;
import com.example.inventory.app.support.StockLedgerSupport;
import com.example.inventory.client.dto.StockResponse;
import com.example.inventory.client.dto.command.AddStockCmd;
import com.example.inventory.domain.gateway.MerchantStockGateway;
import com.example.inventory.domain.model.MerchantStock;
import com.example.inventory.infrastructure.po.SkuPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 增加库存 CmdExe */
@Component
@RequiredArgsConstructor
public class AddStockCmdExe {

    private final MerchantStockGateway merchantStockGateway;
    private final SkuSupport skuSupport;
    private final StockLedgerSupport stockLedgerSupport;
    private final StockAssembler stockAssembler;

    @Transactional
    public StockResponse execute(AddStockCmd cmd) {
        SkuPO sku = skuSupport.requireSku(cmd.getSkuId(), cmd.getMerchantId());
        MerchantStock stock = merchantStockGateway.find(cmd.getMerchantId(), cmd.getSkuId())
                .orElse(new MerchantStock(cmd.getMerchantId(), cmd.getSkuId(), 0));
        stock.add(cmd.getQuantity());
        merchantStockGateway.save(stock);
        stockLedgerSupport.insertStockLedger(cmd.getMerchantId(), cmd.getSkuId(), cmd.getQuantity(), stock.getQuantity(), "ADD", null);
        return stockAssembler.toStockResponse(cmd.getMerchantId(), cmd.getSkuId(), sku, stock.getQuantity(), false);
    }
}
