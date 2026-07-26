package com.example.inventory.app.service;

import com.example.inventory.app.executor.query.GetSkuPriceQryExe;
import com.example.inventory.app.executor.query.GetStockQryExe;
import com.example.inventory.app.executor.query.GetStockQuantityQryExe;
import com.example.inventory.app.executor.query.ListCatalogQryExe;
import com.example.inventory.app.executor.query.ListMerchantProductsQryExe;
import com.example.inventory.client.api.StockQueryServiceI;
import com.example.inventory.client.dto.ProductResponse;
import com.example.inventory.client.dto.StockResponse;
import com.example.inventory.client.dto.query.GetSkuPriceQry;
import com.example.inventory.client.dto.query.GetStockQry;
import com.example.inventory.client.dto.query.GetStockQuantityQry;
import com.example.inventory.client.dto.query.ListMerchantProductsQry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/** 库存读操作服务实现（COLA 薄门面） */
@Service
@RequiredArgsConstructor
public class StockQueryServiceImpl implements StockQueryServiceI {

    private final ListCatalogQryExe listCatalogQryExe;
    private final ListMerchantProductsQryExe listMerchantProductsQryExe;
    private final GetStockQryExe getStockQryExe;
    private final GetSkuPriceQryExe getSkuPriceQryExe;
    private final GetStockQuantityQryExe getStockQuantityQryExe;

    @Override
    public List<ProductResponse> listCatalog() {
        return listCatalogQryExe.execute();
    }

    @Override
    public List<ProductResponse> listMerchantProducts(ListMerchantProductsQry qry) {
        return listMerchantProductsQryExe.execute(qry);
    }

    @Override
    public StockResponse getStock(GetStockQry qry) {
        return getStockQryExe.execute(qry);
    }

    @Override
    public BigDecimal getSkuPrice(GetSkuPriceQry qry) {
        return getSkuPriceQryExe.execute(qry);
    }

    @Override
    public int getStockQuantity(GetStockQuantityQry qry) {
        return getStockQuantityQryExe.execute(qry);
    }
}
