package com.example.account.app.executor.query;

import com.example.account.app.support.WalletLedgerSupport;
import com.example.account.client.dto.WalletLedgerResponse;
import com.example.account.client.dto.query.ListMerchantWalletLedgersQry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/** 查询商家钱包流水 QryExe */
@Component
@RequiredArgsConstructor
public class ListMerchantWalletLedgersQryExe {

    private final WalletLedgerSupport walletLedgerSupport;

    public List<WalletLedgerResponse> execute(ListMerchantWalletLedgersQry qry) {
        return walletLedgerSupport.listLedgers(WalletLedgerSupport.OWNER_MERCHANT, qry.getMerchantId());
    }
}
