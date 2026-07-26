package com.example.account.app.executor.query;

import com.example.account.app.support.WalletLedgerSupport;
import com.example.account.client.dto.WalletLedgerResponse;
import com.example.account.client.dto.query.ListUserWalletLedgersQry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/** 查询用户钱包流水 QryExe */
@Component
@RequiredArgsConstructor
public class ListUserWalletLedgersQryExe {

    private final WalletLedgerSupport walletLedgerSupport;

    public List<WalletLedgerResponse> execute(ListUserWalletLedgersQry qry) {
        return walletLedgerSupport.listLedgers(WalletLedgerSupport.OWNER_USER, qry.getUserId());
    }
}
