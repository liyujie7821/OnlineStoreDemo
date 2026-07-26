package com.example.inventory.adapter.web;

import com.example.common.core.result.Result;
import com.example.inventory.client.api.StockQueryServiceI;
import com.example.inventory.client.api.StockServiceI;
import com.example.inventory.client.dto.ProductResponse;
import com.example.inventory.client.dto.command.CreateProductCmd;
import com.example.inventory.client.dto.command.RestockCmd;
import com.example.inventory.client.dto.query.ListMerchantProductsQry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 商家商品管理 REST 控制器 */
@Tag(name = "商家商品", description = "商家上架商品、补货、查询商品列表")
@RestController
@RequestMapping("/api/merchants/{merchantId}/products")
@RequiredArgsConstructor
public class MerchantProductController {

    private final StockServiceI stockService;
    private final StockQueryServiceI stockQueryService;

    @Operation(summary = "查询商家商品列表")
    @GetMapping
    public Result<List<ProductResponse>> list(@PathVariable Long merchantId) {
        ListMerchantProductsQry qry = new ListMerchantProductsQry();
        qry.setMerchantId(merchantId);
        return Result.ok(stockQueryService.listMerchantProducts(qry));
    }

    @Operation(summary = "上架新商品")
    @PostMapping
    public Result<ProductResponse> create(@PathVariable Long merchantId, @Valid @RequestBody CreateProductCmd cmd) {
        cmd.setMerchantId(merchantId);
        return Result.ok(stockService.createProduct(cmd));
    }

    @Operation(summary = "商品补货")
    @PostMapping("/{skuId}/restock")
    public Result<ProductResponse> restock(
            @PathVariable Long merchantId,
            @PathVariable Long skuId,
            @Valid @RequestBody RestockCmd cmd) {
        cmd.setMerchantId(merchantId);
        cmd.setSkuId(skuId);
        return Result.ok(stockService.restock(cmd));
    }
}
