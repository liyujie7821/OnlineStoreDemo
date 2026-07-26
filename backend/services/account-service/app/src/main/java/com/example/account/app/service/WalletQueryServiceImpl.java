package com.example.account.app.service;

import com.example.account.app.executor.query.GetMerchantWalletQryExe;
import com.example.account.app.executor.query.GetUserWalletQryExe;
import com.example.account.app.executor.query.ListMerchantIdsQryExe;
import com.example.account.app.executor.query.ListMerchantWalletLedgersQryExe;
import com.example.account.app.executor.query.ListUserWalletLedgersQryExe;
import com.example.account.app.executor.query.SumMerchantCreditAmountQryExe;
import com.example.account.client.api.WalletQueryServiceI;
import com.example.account.client.dto.MerchantWalletResponse;
import com.example.account.client.dto.WalletLedgerResponse;
import com.example.account.client.dto.WalletResponse;
import com.example.account.client.dto.query.GetMerchantWalletQry;
import com.example.account.client.dto.query.GetUserWalletQry;
import com.example.account.client.dto.query.ListMerchantWalletLedgersQry;
import com.example.account.client.dto.query.ListUserWalletLedgersQry;
import com.example.account.client.dto.query.SumMerchantCreditAmountQry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 钱包读操作服务实现（COLA 薄门面）。
 */
@Service
@RequiredArgsConstructor
public class WalletQueryServiceImpl implements WalletQueryServiceI {

    private final GetUserWalletQryExe getUserWalletQryExe;
    private final GetMerchantWalletQryExe getMerchantWalletQryExe;
    private final ListUserWalletLedgersQryExe listUserWalletLedgersQryExe;
    private final ListMerchantWalletLedgersQryExe listMerchantWalletLedgersQryExe;
    private final ListMerchantIdsQryExe listMerchantIdsQryExe;
    private final SumMerchantCreditAmountQryExe sumMerchantCreditAmountQryExe;

    @Override
    public WalletResponse getUserWallet(GetUserWalletQry qry) {
        return getUserWalletQryExe.execute(qry);
    }

    @Override
    public MerchantWalletResponse getMerchantWallet(GetMerchantWalletQry qry) {
        return getMerchantWalletQryExe.execute(qry);
    }

    @Override
    public List<WalletLedgerResponse> listUserLedgers(ListUserWalletLedgersQry qry) {
        return listUserWalletLedgersQryExe.execute(qry);
    }

    @Override
    public List<WalletLedgerResponse> listMerchantLedgers(ListMerchantWalletLedgersQry qry) {
        return listMerchantWalletLedgersQryExe.execute(qry);
    }

    @Override
    public List<Long> listMerchantIds() {
        return listMerchantIdsQryExe.execute();
    }

    @Override
    public BigDecimal sumMerchantCreditAmount(SumMerchantCreditAmountQry qry) {
        return sumMerchantCreditAmountQryExe.execute(qry);
    }
}
