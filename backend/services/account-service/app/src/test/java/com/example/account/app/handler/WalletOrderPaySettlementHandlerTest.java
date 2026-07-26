package com.example.account.app.handler;

import com.example.account.client.api.WalletServiceI;
import com.example.account.client.dto.command.SettleOrderPaymentCmd;
import com.example.order.client.event.OrderPaySettlementEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

/** {@link WalletOrderPaySettlementHandler} 单元测试 */
@ExtendWith(MockitoExtension.class)
class WalletOrderPaySettlementHandlerTest {

    @Mock
    private WalletServiceI walletService;

    @InjectMocks
    private WalletOrderPaySettlementHandler handler;

    @Test
    void onOrderPaySettlement_delegatesToWallet() {
        OrderPaySettlementEvent event = new OrderPaySettlementEvent(
                10L, 1L, 1L, 1L, 2, new BigDecimal("198.00"), "ORDER:10");

        handler.onOrderPaySettlement(event);

        ArgumentCaptor<SettleOrderPaymentCmd> captor = ArgumentCaptor.forClass(SettleOrderPaymentCmd.class);
        verify(walletService).settleOrderPayment(captor.capture());
        assertEquals(10L, captor.getValue().getOrderId());
        assertEquals(1L, captor.getValue().getUserId());
    }
}
