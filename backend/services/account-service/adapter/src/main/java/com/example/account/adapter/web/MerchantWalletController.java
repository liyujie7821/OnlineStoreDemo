package com.example.account.adapter.web;

import com.example.account.client.api.WalletQueryServiceI;
import com.example.account.client.dto.MerchantWalletResponse;
import com.example.account.client.dto.WalletLedgerResponse;
import com.example.account.client.dto.query.GetMerchantWalletQry;
import com.example.account.client.dto.query.ListMerchantWalletLedgersQry;
import com.example.common.core.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 商家钱包 REST 控制器 */
@Tag(name = "商家钱包", description = "商家钱包余额查询")
@RestController
@RequestMapping("/api/merchants/{merchantId}/wallet")
@RequiredArgsConstructor
public class MerchantWalletController {

    private final WalletQueryServiceI walletQueryService;

    @Operation(summary = "查询商家钱包")
    @GetMapping
    public Result<MerchantWalletResponse> getWallet(@PathVariable Long merchantId) {
        GetMerchantWalletQry qry = new GetMerchantWalletQry();
        qry.setMerchantId(merchantId);
        return Result.ok(walletQueryService.getMerchantWallet(qry));
    }

    @Operation(summary = "查询商家钱包流水")
    @GetMapping("/ledgers")
    public Result<List<WalletLedgerResponse>> listLedgers(@PathVariable Long merchantId) {
        ListMerchantWalletLedgersQry qry = new ListMerchantWalletLedgersQry();
        qry.setMerchantId(merchantId);
        return Result.ok(walletQueryService.listMerchantLedgers(qry));
    }
}
