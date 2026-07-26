package com.example.settlement.app.executor;

import com.example.account.client.api.WalletQueryServiceI;
import com.example.account.client.dto.query.GetMerchantWalletQry;
import com.example.account.client.dto.query.SumMerchantCreditAmountQry;
import com.example.order.client.api.OrderQueryServiceI;
import com.example.order.client.dto.query.SumPaidAmountQry;
import com.example.settlement.app.assembler.SettlementAssembler;
import com.example.settlement.client.dto.SettlementResponse;
import com.example.settlement.client.dto.command.RunDailySettlementCmd;
import com.example.settlement.domain.gateway.DailySettlementGateway;
import com.example.settlement.domain.model.DailySettlement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** 执行日结算 CmdExe */
@Slf4j
@Component
@RequiredArgsConstructor
public class RunDailySettlementCmdExe {

    private final DailySettlementGateway dailySettlementGateway;
    private final OrderQueryServiceI orderQueryService;
    private final WalletQueryServiceI walletQueryService;
    private final SettlementAssembler settlementAssembler;

    @Transactional
    public SettlementResponse execute(RunDailySettlementCmd cmd) {
        BigDecimal soldAmount = orderQueryService.sumPaidAmount(
                SumPaidAmountQry.builder().merchantId(cmd.getMerchantId()).date(cmd.getDate()).build());
        BigDecimal dailyCreditedAmount = walletQueryService.sumMerchantCreditAmount(
                SumMerchantCreditAmountQry.builder().merchantId(cmd.getMerchantId()).date(cmd.getDate()).build());
        GetMerchantWalletQry walletQry = new GetMerchantWalletQry();
        walletQry.setMerchantId(cmd.getMerchantId());
        BigDecimal accountBalance = walletQueryService.getMerchantWallet(walletQry).getBalance();

        DailySettlement settlement = dailySettlementGateway.find(cmd.getMerchantId(), cmd.getDate())
                .orElseGet(() -> new DailySettlement(cmd.getMerchantId(), cmd.getDate()));
        settlement.reconcile(soldAmount, accountBalance, dailyCreditedAmount);
        dailySettlementGateway.save(settlement);

        log.info("[Settlement] merchantId={} date={} sold={} credited={} balance={} matched={}",
                cmd.getMerchantId(), cmd.getDate(), soldAmount, dailyCreditedAmount, accountBalance,
                settlement.isMatched());

        return settlementAssembler.toResponse(settlement);
    }
}
