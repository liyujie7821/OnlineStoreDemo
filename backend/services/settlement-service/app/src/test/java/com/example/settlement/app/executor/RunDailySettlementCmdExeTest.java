package com.example.settlement.app.executor;

import com.example.account.client.api.WalletQueryServiceI;
import com.example.account.client.dto.MerchantWalletResponse;
import com.example.account.client.dto.query.GetMerchantWalletQry;
import com.example.account.client.dto.query.SumMerchantCreditAmountQry;
import com.example.order.client.api.OrderQueryServiceI;
import com.example.order.client.dto.query.SumPaidAmountQry;
import com.example.settlement.app.assembler.SettlementAssembler;
import com.example.settlement.client.dto.SettlementResponse;
import com.example.settlement.client.dto.command.RunDailySettlementCmd;
import com.example.settlement.domain.gateway.DailySettlementGateway;
import com.example.settlement.domain.model.DailySettlement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** {@link RunDailySettlementCmdExe} 单元测试 */
@ExtendWith(MockitoExtension.class)
class RunDailySettlementCmdExeTest {

    private static final Long MERCHANT_ID = 1L;
    private static final LocalDate DATE = LocalDate.of(2026, 7, 24);

    @Mock
    private DailySettlementGateway dailySettlementGateway;
    @Mock
    private OrderQueryServiceI orderQueryService;
    @Mock
    private WalletQueryServiceI walletQueryService;
    @Mock
    private SettlementAssembler settlementAssembler;

    @InjectMocks
    private RunDailySettlementCmdExe runDailySettlementCmdExe;

    @Test
    void execute_whenMatched_persistsSettlement() {
        when(dailySettlementGateway.find(MERCHANT_ID, DATE)).thenReturn(Optional.empty());
        when(orderQueryService.sumPaidAmount(any(SumPaidAmountQry.class))).thenReturn(new BigDecimal("300.00"));
        when(walletQueryService.sumMerchantCreditAmount(any(SumMerchantCreditAmountQry.class)))
                .thenReturn(new BigDecimal("300.00"));
        when(walletQueryService.getMerchantWallet(any(GetMerchantWalletQry.class))).thenReturn(
                MerchantWalletResponse.builder().merchantId(MERCHANT_ID).balance(new BigDecimal("300.00")).build());
        when(settlementAssembler.toResponse(any(DailySettlement.class))).thenAnswer(invocation -> {
            DailySettlement settlement = invocation.getArgument(0);
            return SettlementResponse.builder()
                    .merchantId(settlement.getMerchantId())
                    .settlementDate(settlement.getSettlementDate())
                    .soldAmount(settlement.getSoldAmount())
                    .accountBalance(settlement.getAccountBalance())
                    .matched(settlement.isMatched())
                    .status(settlement.getStatus().name())
                    .stub(false)
                    .build();
        });

        SettlementResponse response = runDailySettlementCmdExe.execute(
                RunDailySettlementCmd.builder().merchantId(MERCHANT_ID).date(DATE).build());

        assertEquals("MATCHED", response.getStatus());
        assertTrue(response.isMatched());
        verify(dailySettlementGateway).save(any(DailySettlement.class));
    }

    @Test
    void execute_whenAlreadyExists_reconcilesAgain() {
        DailySettlement existing = new DailySettlement(MERCHANT_ID, DATE);
        existing.assignId(9L);
        existing.reconcile(new BigDecimal("100.00"), new BigDecimal("100.00"), new BigDecimal("100.00"));
        when(dailySettlementGateway.find(MERCHANT_ID, DATE)).thenReturn(Optional.of(existing));
        when(orderQueryService.sumPaidAmount(any(SumPaidAmountQry.class))).thenReturn(new BigDecimal("297.00"));
        when(walletQueryService.sumMerchantCreditAmount(any(SumMerchantCreditAmountQry.class)))
                .thenReturn(new BigDecimal("297.00"));
        when(walletQueryService.getMerchantWallet(any(GetMerchantWalletQry.class))).thenReturn(
                MerchantWalletResponse.builder().merchantId(MERCHANT_ID).balance(new BigDecimal("297.00")).build());
        when(settlementAssembler.toResponse(existing)).thenReturn(
                SettlementResponse.builder()
                        .merchantId(MERCHANT_ID)
                        .soldAmount(new BigDecimal("297.00"))
                        .accountBalance(new BigDecimal("297.00"))
                        .status("MATCHED")
                        .matched(true)
                        .build());

        SettlementResponse response = runDailySettlementCmdExe.execute(
                RunDailySettlementCmd.builder().merchantId(MERCHANT_ID).date(DATE).build());

        assertEquals("MATCHED", response.getStatus());
        assertEquals(new BigDecimal("297.00"), existing.getSoldAmount());
        verify(dailySettlementGateway).save(existing);
        verify(orderQueryService).sumPaidAmount(any());
        verify(walletQueryService).sumMerchantCreditAmount(any());
    }
}
