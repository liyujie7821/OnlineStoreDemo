package com.example.inventory.client.api;

import com.example.inventory.client.dto.ProductResponse;
import com.example.inventory.client.dto.StockResponse;
import com.example.inventory.client.dto.command.AddStockCmd;
import com.example.inventory.client.dto.command.CreateProductCmd;
import com.example.inventory.client.dto.command.DeductStockCmd;
import com.example.inventory.client.dto.command.RestockCmd;

/**
 * 库存写操作服务接口（COLA Client API）。
 */
public interface StockServiceI {

    ProductResponse createProduct(CreateProductCmd cmd);

    ProductResponse restock(RestockCmd cmd);

    StockResponse addStock(AddStockCmd cmd);

    void deductStock(DeductStockCmd cmd);
}
