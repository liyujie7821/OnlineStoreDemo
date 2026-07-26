package com.example.account.app.executor;

import com.example.account.app.support.WalletLedgerSupport;
import com.example.account.domain.gateway.UserAccountGateway;
import com.example.account.domain.model.Money;
import com.example.account.domain.model.UserAccount;
import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** {@link DebitUserCmdExe} 单元测试 */
@ExtendWith(MockitoExtension.class)
class DebitUserCmdExeTest {

    private static final Long USER_ID = 1L;

    @Mock
    private UserAccountGateway userAccountGateway;
    @Mock
    private WalletLedgerSupport walletLedgerSupport;

    @InjectMocks
    private DebitUserCmdExe debitUserCmdExe;

    @Test
    void execute_deductsBalanceAndWritesLedger() {
        when(walletLedgerSupport.isLedgerProcessed(any(), any(), any())).thenReturn(false);
        when(userAccountGateway.findByUserIdForUpdate(USER_ID))
                .thenReturn(Optional.of(new UserAccount(USER_ID, Money.cny(new BigDecimal("200.00")))));

        debitUserCmdExe.execute(USER_ID, new BigDecimal("50.00"), "订单支付", "ORDER:1");

        verify(userAccountGateway).save(any(UserAccount.class));
        verify(walletLedgerSupport).insertLedger(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void execute_whenInsufficientBalance_throws() {
        when(walletLedgerSupport.isLedgerProcessed(any(), any(), any())).thenReturn(false);
        when(userAccountGateway.findByUserIdForUpdate(USER_ID))
                .thenReturn(Optional.of(new UserAccount(USER_ID, Money.cny(new BigDecimal("10.00")))));

        BizException ex = assertThrows(BizException.class,
                () -> debitUserCmdExe.execute(USER_ID, new BigDecimal("99.00"), "订单支付", "ORDER:1"));

        assertEquals(ErrorCode.INSUFFICIENT_BALANCE.getCode(), ex.getCode());
        verify(userAccountGateway, never()).save(any());
    }
}
