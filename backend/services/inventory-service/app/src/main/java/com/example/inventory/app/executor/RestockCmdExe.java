package com.example.inventory.app.executor;

import com.example.inventory.app.assembler.StockAssembler;
import com.example.inventory.client.dto.ProductResponse;
import com.example.inventory.client.dto.StockResponse;
import com.example.inventory.client.dto.command.AddStockCmd;
import com.example.inventory.client.dto.command.RestockCmd;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 商品补货 CmdExe */
@Component
@RequiredArgsConstructor
public class RestockCmdExe {

    private final AddStockCmdExe addStockCmdExe;

    @Transactional
    public ProductResponse execute(RestockCmd cmd) {
        StockResponse stockResponse = addStockCmdExe.execute(AddStockCmd.builder()
                .merchantId(cmd.getMerchantId())
                .skuId(cmd.getSkuId())
                .quantity(cmd.getQuantity())
                .build());
        return ProductResponse.builder()
                .skuId(stockResponse.getSkuId())
                .merchantId(stockResponse.getMerchantId())
                .name(stockResponse.getSkuName())
                .price(stockResponse.getUnitPrice())
                .quantity(stockResponse.getQuantity())
                .status(StockAssembler.STATUS_ON_SALE)
                .build();
    }
}
