package com.example.inventory.adapter.web;

import com.example.common.core.result.Result;
import com.example.inventory.client.api.StockQueryServiceI;
import com.example.inventory.client.api.StockServiceI;
import com.example.inventory.client.dto.StockResponse;
import com.example.inventory.client.dto.command.AddStockCmd;
import com.example.inventory.client.dto.query.GetStockQry;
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

/** 商家库存 REST 控制器 */
@Tag(name = "商家库存", description = "商家 SKU 库存补货与查询")
@RestController
@RequestMapping("/api/merchants/{merchantId}/stocks")
@RequiredArgsConstructor
public class MerchantStockController {

    private final StockServiceI stockService;
    private final StockQueryServiceI stockQueryService;

    @Operation(summary = "增加库存")
    @PostMapping
    public Result<StockResponse> addStock(@PathVariable Long merchantId, @Valid @RequestBody AddStockCmd cmd) {
        cmd.setMerchantId(merchantId);
        return Result.ok(stockService.addStock(cmd));
    }

    @Operation(summary = "查询 SKU 库存")
    @GetMapping("/{skuId}")
    public Result<StockResponse> getStock(@PathVariable Long merchantId, @PathVariable Long skuId) {
        GetStockQry qry = new GetStockQry();
        qry.setMerchantId(merchantId);
        qry.setSkuId(skuId);
        return Result.ok(stockQueryService.getStock(qry));
    }
}
