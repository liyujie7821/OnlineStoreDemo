package com.example.inventory.app.handler;

import com.example.inventory.client.api.StockServiceI;
import com.example.inventory.client.dto.command.DeductStockCmd;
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

/** {@link StockOrderPaySettlementHandler} 单元测试 */
@ExtendWith(MockitoExtension.class)
class StockOrderPaySettlementHandlerTest {

    @Mock
    private StockServiceI stockService;

    @InjectMocks
    private StockOrderPaySettlementHandler handler;

    @Test
    void onOrderPaySettlement_deductsStock() {
        OrderPaySettlementEvent event = new OrderPaySettlementEvent(
                10L, 1L, 1L, 1L, 2, new BigDecimal("198.00"), "ORDER:10");

        handler.onOrderPaySettlement(event);

        ArgumentCaptor<DeductStockCmd> captor = ArgumentCaptor.forClass(DeductStockCmd.class);
        verify(stockService).deductStock(captor.capture());
        assertEquals("ORDER:10", captor.getValue().getBizRef());
        assertEquals(2, captor.getValue().getQuantity());
    }
}
