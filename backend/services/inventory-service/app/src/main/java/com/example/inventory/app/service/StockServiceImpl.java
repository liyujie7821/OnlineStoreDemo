package com.example.inventory.app.service;

import com.example.inventory.app.executor.AddStockCmdExe;
import com.example.inventory.app.executor.CreateProductCmdExe;
import com.example.inventory.app.executor.DeductStockCmdExe;
import com.example.inventory.app.executor.RestockCmdExe;
import com.example.inventory.client.api.StockServiceI;
import com.example.inventory.client.dto.ProductResponse;
import com.example.inventory.client.dto.StockResponse;
import com.example.inventory.client.dto.command.AddStockCmd;
import com.example.inventory.client.dto.command.CreateProductCmd;
import com.example.inventory.client.dto.command.DeductStockCmd;
import com.example.inventory.client.dto.command.RestockCmd;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 库存写操作服务实现（COLA 薄门面） */
@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockServiceI {

    private final CreateProductCmdExe createProductCmdExe;
    private final RestockCmdExe restockCmdExe;
    private final AddStockCmdExe addStockCmdExe;
    private final DeductStockCmdExe deductStockCmdExe;

    @Override
    public ProductResponse createProduct(CreateProductCmd cmd) {
        return createProductCmdExe.execute(cmd);
    }

    @Override
    public ProductResponse restock(RestockCmd cmd) {
        return restockCmdExe.execute(cmd);
    }

    @Override
    public StockResponse addStock(AddStockCmd cmd) {
        return addStockCmdExe.execute(cmd);
    }

    @Override
    public void deductStock(DeductStockCmd cmd) {
        deductStockCmdExe.execute(cmd);
    }
}
