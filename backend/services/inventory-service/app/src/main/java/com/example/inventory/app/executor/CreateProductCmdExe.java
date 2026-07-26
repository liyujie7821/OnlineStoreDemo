package com.example.inventory.app.executor;

import com.example.inventory.app.assembler.StockAssembler;
import com.example.inventory.app.support.StockLedgerSupport;
import com.example.inventory.client.dto.ProductResponse;
import com.example.inventory.client.dto.command.CreateProductCmd;
import com.example.inventory.domain.gateway.MerchantStockGateway;
import com.example.inventory.domain.model.MerchantStock;
import com.example.inventory.infrastructure.mapper.SkuMapper;
import com.example.inventory.infrastructure.po.SkuPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 上架新商品 CmdExe */
@Component
@RequiredArgsConstructor
public class CreateProductCmdExe {

    private final MerchantStockGateway merchantStockGateway;
    private final SkuMapper skuMapper;
    private final StockLedgerSupport stockLedgerSupport;
    private final StockAssembler stockAssembler;

    @Transactional
    public ProductResponse execute(CreateProductCmd cmd) {
        SkuPO sku = new SkuPO();
        sku.setMerchantId(cmd.getMerchantId());
        sku.setName(cmd.getName());
        sku.setPrice(cmd.getPrice());
        sku.setStatus(StockAssembler.STATUS_ON_SALE);
        skuMapper.insert(sku);

        int initialQty = cmd.getInitialQuantity();
        MerchantStock stock = new MerchantStock(cmd.getMerchantId(), sku.getId(), initialQty);
        merchantStockGateway.save(stock);
        if (initialQty > 0) {
            stockLedgerSupport.insertStockLedger(cmd.getMerchantId(), sku.getId(), initialQty, stock.getQuantity(), "LIST", null);
        }
        return stockAssembler.toProductResponse(sku, initialQty);
    }
}
