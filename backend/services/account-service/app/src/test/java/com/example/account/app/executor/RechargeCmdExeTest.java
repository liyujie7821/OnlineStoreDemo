package com.example.account.app.executor;

import com.example.account.app.assembler.WalletAssembler;
import com.example.account.app.support.WalletLedgerSupport;
import com.example.account.client.dto.WalletResponse;
import com.example.account.client.dto.command.RechargeCmd;
import com.example.account.domain.gateway.IdempotencyGateway;
import com.example.account.domain.gateway.UserAccountGateway;
import com.example.account.domain.model.Money;
import com.example.account.domain.model.UserAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** {@link RechargeCmdExe} 单元测试 */
@ExtendWith(MockitoExtension.class)
class RechargeCmdExeTest {

    private static final Long USER_ID = 1L;

    @Mock
    private UserAccountGateway userAccountGateway;
    @Mock
    private IdempotencyGateway idempotencyGateway;
    @Mock
    private WalletLedgerSupport walletLedgerSupport;
    @Mock
    private WalletAssembler walletAssembler;

    @InjectMocks
    private RechargeCmdExe rechargeCmdExe;

    private RechargeCmd cmd;

    @BeforeEach
    void setUp() {
        cmd = new RechargeCmd();
        cmd.setUserId(USER_ID);
        cmd.setAmount(new BigDecimal("100.00"));
        cmd.setCurrency("CNY");
    }

    @Test
    void execute_withoutIdempotencyKey_recharges() {
        when(userAccountGateway.findByUserIdForUpdate(USER_ID))
                .thenReturn(Optional.of(new UserAccount(USER_ID, Money.cny(new BigDecimal("1000.00")))));
        when(walletAssembler.toUserWalletResponse(USER_ID, new BigDecimal("1100.00"), "CNY", false))
                .thenReturn(WalletResponse.builder().userId(USER_ID).balance(new BigDecimal("1100.00")).build());

        WalletResponse response = rechargeCmdExe.execute(cmd);

        assertEquals(new BigDecimal("1100.00"), response.getBalance());
        verify(idempotencyGateway, never()).markPending(any(), any());
        verify(userAccountGateway).save(any(UserAccount.class));
    }
}
