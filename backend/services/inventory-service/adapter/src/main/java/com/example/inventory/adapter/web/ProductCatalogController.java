package com.example.inventory.adapter.web;

import com.example.common.core.result.Result;
import com.example.inventory.client.api.StockQueryServiceI;
import com.example.inventory.client.dto.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 商品 catalog 接口（用户选购） */
@Tag(name = "商品目录", description = "用户端浏览在售商品")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductCatalogController {

    private final StockQueryServiceI stockQueryService;

    @Operation(summary = "查询在售商品列表")
    @GetMapping
    public Result<List<ProductResponse>> listOnSale() {
        return Result.ok(stockQueryService.listCatalog());
    }
}
