package com.example.order.app.executor;

import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import com.example.common.core.lock.JvmLock;
import com.example.inventory.client.api.StockQueryServiceI;
import com.example.inventory.client.dto.query.GetSkuPriceQry;
import com.example.inventory.client.dto.query.GetStockQuantityQry;
import com.example.order.app.assembler.OrderAssembler;
import com.example.order.app.service.PaymentOrchestrator;
import com.example.order.client.dto.OrderResponse;
import com.example.order.client.dto.command.CreateOrderCmd;
import com.example.order.domain.gateway.PurchaseOrderGateway;
import com.example.order.domain.model.PurchaseOrder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link CreateOrderCmdExe} 单元测试。
 */
@ExtendWith(MockitoExtension.class)
class CreateOrderCmdExeTest {

    private static final Long USER_ID = 1L;
    private static final Long MERCHANT_ID = 1L;
    private static final Long SKU_ID = 1L;

    @Mock
    private PurchaseOrderGateway purchaseOrderGateway;
    @Mock
    private StockQueryServiceI stockQueryService;
    @Mock
    private OrderAssembler orderAssembler;

    @InjectMocks
    private CreateOrderCmdExe createOrderCmdExe;

    /** 校验通过后应落待付款单 */
    @Test
    void execute_savesPendingOrder() {
        CreateOrderCmd cmd = buildCmd(2);
        PurchaseOrder order = new PurchaseOrder(USER_ID, MERCHANT_ID, SKU_ID, 2, new BigDecimal("198.00"));
        order.assignId(10L);
        when(stockQueryService.getSkuPrice(any(GetSkuPriceQry.class))).thenReturn(new BigDecimal("99.00"));
        when(stockQueryService.getStockQuantity(any(GetStockQuantityQry.class))).thenReturn(100);
        doAnswer(invocation -> {
            PurchaseOrder saved = invocation.getArgument(0);
            saved.assignId(10L);
            return null;
        }).when(purchaseOrderGateway).save(any(PurchaseOrder.class));
        when(orderAssembler.toResponse(any(), any(Boolean.class))).thenReturn(
                OrderResponse.builder().orderId(10L).status("PENDING").totalAmount(new BigDecimal("198.00")).build());

        OrderResponse response = createOrderCmdExe.execute(cmd);

        assertEquals(10L, response.getOrderId());
        assertEquals("PENDING", response.getStatus());
    }

    /** 库存不足时不应创建订单 */
    @Test
    void execute_whenStockInsufficient_throws() {
        CreateOrderCmd cmd = buildCmd(100);
        when(stockQueryService.getSkuPrice(any(GetSkuPriceQry.class))).thenReturn(new BigDecimal("99.00"));
        when(stockQueryService.getStockQuantity(any(GetStockQuantityQry.class))).thenReturn(10);

        assertThrows(BizException.class, () -> createOrderCmdExe.execute(cmd));
        verify(purchaseOrderGateway, never()).save(any());
    }

    private CreateOrderCmd buildCmd(int quantity) {
        CreateOrderCmd cmd = new CreateOrderCmd();
        cmd.setUserId(USER_ID);
        cmd.setMerchantId(MERCHANT_ID);
        cmd.setSkuId(SKU_ID);
        cmd.setQuantity(quantity);
        return cmd;
    }
}
