package com.example.account.app.executor.query;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.account.app.support.WalletLedgerSupport;
import com.example.account.client.dto.query.SumMerchantCreditAmountQry;
import com.example.account.infrastructure.mapper.WalletLedgerMapper;
import com.example.account.infrastructure.po.WalletLedgerPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** 汇总商户某日收款流水金额 QryExe */
@Component
@RequiredArgsConstructor
public class SumMerchantCreditAmountQryExe {

    private final WalletLedgerMapper walletLedgerMapper;

    public BigDecimal execute(SumMerchantCreditAmountQry qry) {
        LocalDateTime start = qry.getDate().atStartOfDay();
        LocalDateTime end = qry.getDate().atTime(LocalTime.MAX);
        List<WalletLedgerPO> ledgers = walletLedgerMapper.selectList(
                Wrappers.<WalletLedgerPO>lambdaQuery()
                        .eq(WalletLedgerPO::getOwnerType, WalletLedgerSupport.OWNER_MERCHANT)
                        .eq(WalletLedgerPO::getOwnerId, qry.getMerchantId())
                        .eq(WalletLedgerPO::getChangeType, "CREDIT")
                        .ge(WalletLedgerPO::getCreateTime, start)
                        .le(WalletLedgerPO::getCreateTime, end));
        return ledgers.stream()
                .map(WalletLedgerPO::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
