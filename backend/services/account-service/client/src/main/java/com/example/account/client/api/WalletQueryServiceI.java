package com.example.account.client.api;

import com.example.account.client.dto.MerchantWalletResponse;
import com.example.account.client.dto.WalletLedgerResponse;
import com.example.account.client.dto.WalletResponse;
import com.example.account.client.dto.query.GetMerchantWalletQry;
import com.example.account.client.dto.query.GetUserWalletQry;
import com.example.account.client.dto.query.ListMerchantWalletLedgersQry;
import com.example.account.client.dto.query.ListUserWalletLedgersQry;
import com.example.account.client.dto.query.SumMerchantCreditAmountQry;

import java.math.BigDecimal;
import java.util.List;

/**
 * 钱包读操作服务接口（COLA Client API）。
 */
public interface WalletQueryServiceI {

    /** 查询用户钱包余额 */
    WalletResponse getUserWallet(GetUserWalletQry qry);

    /** 查询商家钱包余额 */
    MerchantWalletResponse getMerchantWallet(GetMerchantWalletQry qry);

    /** 查询用户钱包流水 */
    List<WalletLedgerResponse> listUserLedgers(ListUserWalletLedgersQry qry);

    /** 查询商家钱包流水 */
    List<WalletLedgerResponse> listMerchantLedgers(ListMerchantWalletLedgersQry qry);

    /** 查询全部已有账户的商户 ID（供日结任务） */
    List<Long> listMerchantIds();

    /** 汇总商户某日收款流水金额（供日结对账） */
    BigDecimal sumMerchantCreditAmount(SumMerchantCreditAmountQry qry);
}
