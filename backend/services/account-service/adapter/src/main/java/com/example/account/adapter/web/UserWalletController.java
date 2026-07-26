package com.example.account.adapter.web;

import com.example.account.client.api.WalletQueryServiceI;
import com.example.account.client.api.WalletServiceI;
import com.example.account.client.dto.WalletLedgerResponse;
import com.example.account.client.dto.WalletResponse;
import com.example.account.client.dto.command.RechargeCmd;
import com.example.account.client.dto.query.GetUserWalletQry;
import com.example.account.client.dto.query.ListUserWalletLedgersQry;
import com.example.common.core.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 用户钱包 REST 控制器 */
@Tag(name = "用户钱包", description = "用户钱包余额查询与充值")
@RestController
@RequestMapping("/api/users/{userId}/wallet")
@RequiredArgsConstructor
public class UserWalletController {

    private final WalletServiceI walletService;
    private final WalletQueryServiceI walletQueryService;

    @Operation(summary = "查询用户钱包")
    @GetMapping
    public Result<WalletResponse> getWallet(@PathVariable Long userId) {
        GetUserWalletQry qry = new GetUserWalletQry();
        qry.setUserId(userId);
        return Result.ok(walletQueryService.getUserWallet(qry));
    }

    @Operation(summary = "查询用户钱包流水")
    @GetMapping("/ledgers")
    public Result<List<WalletLedgerResponse>> listLedgers(@PathVariable Long userId) {
        ListUserWalletLedgersQry qry = new ListUserWalletLedgersQry();
        qry.setUserId(userId);
        return Result.ok(walletQueryService.listUserLedgers(qry));
    }

    @Operation(summary = "用户充值")
    @PostMapping("/recharges")
    public Result<WalletResponse> recharge(
            @PathVariable Long userId,
            @Valid @RequestBody RechargeCmd cmd,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        cmd.setUserId(userId);
        cmd.setIdempotencyKey(idempotencyKey);
        return Result.ok(walletService.recharge(cmd));
    }
}
