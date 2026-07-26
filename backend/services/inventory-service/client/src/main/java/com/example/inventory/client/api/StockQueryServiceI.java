package com.example.inventory.client.api;

import com.example.inventory.client.dto.ProductResponse;
import com.example.inventory.client.dto.StockResponse;
import com.example.inventory.client.dto.query.GetSkuPriceQry;
import com.example.inventory.client.dto.query.GetStockQry;
import com.example.inventory.client.dto.query.GetStockQuantityQry;
import com.example.inventory.client.dto.query.ListMerchantProductsQry;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存读操作服务接口（COLA Client API）。
 */
public interface StockQueryServiceI {

    List<ProductResponse> listCatalog();

    List<ProductResponse> listMerchantProducts(ListMerchantProductsQry qry);

    StockResponse getStock(GetStockQry qry);

    BigDecimal getSkuPrice(GetSkuPriceQry qry);

    int getStockQuantity(GetStockQuantityQry qry);
}
