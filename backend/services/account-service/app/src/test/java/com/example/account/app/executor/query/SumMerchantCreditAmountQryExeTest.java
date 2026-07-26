package com.example.account.app.executor.query;

import com.example.account.client.dto.query.SumMerchantCreditAmountQry;
import com.example.account.infrastructure.mapper.WalletLedgerMapper;
import com.example.account.infrastructure.po.WalletLedgerPO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** {@link SumMerchantCreditAmountQryExe} 单元测试 */
@ExtendWith(MockitoExtension.class)
class SumMerchantCreditAmountQryExeTest {

    @Mock
    private WalletLedgerMapper walletLedgerMapper;

    @InjectMocks
    private SumMerchantCreditAmountQryExe sumMerchantCreditAmountQryExe;

    @Test
    void execute_sumsCreditLedgersOnDate() {
        LocalDate date = LocalDate.of(2026, 7, 26);
        when(walletLedgerMapper.selectList(any())).thenReturn(List.of(
                credit(new BigDecimal("99.00"), date.atTime(10, 0)),
                credit(new BigDecimal("198.00"), date.atTime(15, 30))));

        BigDecimal total = sumMerchantCreditAmountQryExe.execute(
                SumMerchantCreditAmountQry.builder().merchantId(1L).date(date).build());

        assertEquals(new BigDecimal("297.00"), total);
    }

    @Test
    void execute_whenNoLedgers_returnsZero() {
        when(walletLedgerMapper.selectList(any())).thenReturn(List.of());

        BigDecimal total = sumMerchantCreditAmountQryExe.execute(
                SumMerchantCreditAmountQry.builder().merchantId(1L).date(LocalDate.of(2026, 7, 26)).build());

        assertEquals(BigDecimal.ZERO, total);
    }

    private WalletLedgerPO credit(BigDecimal amount, LocalDateTime createTime) {
        WalletLedgerPO po = new WalletLedgerPO();
        po.setOwnerType("MERCHANT");
        po.setOwnerId(1L);
        po.setChangeType("CREDIT");
        po.setAmount(amount);
        po.setCreateTime(createTime);
        return po;
    }
}
