package com.example.order.app.executor;

import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import com.example.common.core.lock.JvmLock;
import com.example.inventory.client.api.StockQueryServiceI;
import com.example.inventory.client.dto.query.GetStockQuantityQry;
import com.example.order.app.assembler.OrderAssembler;
import com.example.order.app.service.PaymentOrchestrator;
import com.example.order.client.dto.OrderResponse;
import com.example.order.client.dto.command.PayOrderCmd;
import com.example.order.domain.gateway.PurchaseOrderGateway;
import com.example.order.domain.model.OrderStatus;
import com.example.order.domain.model.PurchaseOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link PayOrderCmdExe} 单元测试。
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PayOrderCmdExeTest {

    private static final Long USER_ID = 1L;

    @Mock
    private PurchaseOrderGateway purchaseOrderGateway;
    @Mock
    private PaymentOrchestrator paymentOrchestrator;
    @Mock
    private StockQueryServiceI stockQueryService;
    @Mock
    private OrderAssembler orderAssembler;
    @Mock
    private JvmLock jvmLock;

    @InjectMocks
    private PayOrderCmdExe payOrderCmdExe;

    @BeforeEach
    void setUp() {
        when(jvmLock.executeWithLock(anyString(), anyLong(), any())).thenAnswer(invocation -> {
            JvmLock.LockedAction<?> action = invocation.getArgument(2);
            return action.execute();
        });
    }

    /** 支付成功应发布结算事件并更新订单 */
    @Test
    void execute_success() {
        PurchaseOrder order = pendingOrder(10L, LocalDateTime.now());
        when(purchaseOrderGateway.findById(10L)).thenReturn(Optional.of(order));
        when(stockQueryService.getStockQuantity(any(GetStockQuantityQry.class))).thenReturn(100);
        when(orderAssembler.isExpired(order)).thenReturn(false);
        when(orderAssembler.toResponse(order, false)).thenReturn(
                OrderResponse.builder().orderId(10L).status("PAID").build());

        PayOrderCmd cmd = new PayOrderCmd();
        cmd.setOrderId(10L);
        cmd.setUserId(USER_ID);
        OrderResponse response = payOrderCmdExe.execute(cmd);

        assertEquals("PAID", response.getStatus());
        verify(paymentOrchestrator).settle(order);
        verify(purchaseOrderGateway).update(order);
    }

    /** 结算失败时应向上抛出业务异常 */
    @Test
    void execute_whenSettlementFails_propagatesException() {
        PurchaseOrder order = pendingOrder(10L, LocalDateTime.now());
        when(purchaseOrderGateway.findById(10L)).thenReturn(Optional.of(order));
        when(stockQueryService.getStockQuantity(any(GetStockQuantityQry.class))).thenReturn(100);
        when(orderAssembler.isExpired(order)).thenReturn(false);
        doThrow(new BizException(ErrorCode.INSUFFICIENT_BALANCE.getCode(), "余额不足"))
                .when(paymentOrchestrator).settle(order);

        PayOrderCmd cmd = new PayOrderCmd();
        cmd.setOrderId(10L);
        cmd.setUserId(USER_ID);
        BizException ex = assertThrows(BizException.class, () -> payOrderCmdExe.execute(cmd));
        assertEquals(ErrorCode.INSUFFICIENT_BALANCE.getCode(), ex.getCode());
    }

    /** 超时订单支付时应自动取消 */
    @Test
    void execute_whenExpired_cancelsOrder() {
        PurchaseOrder order = pendingOrder(10L, LocalDateTime.now().minusMinutes(11));
        when(purchaseOrderGateway.findById(10L)).thenReturn(Optional.of(order));
        when(orderAssembler.isExpired(order)).thenReturn(true);

        PayOrderCmd cmd = new PayOrderCmd();
        cmd.setOrderId(10L);
        cmd.setUserId(USER_ID);
        BizException ex = assertThrows(BizException.class, () -> payOrderCmdExe.execute(cmd));
        assertEquals("订单已超时取消，请重新下单", ex.getMessage());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    private PurchaseOrder pendingOrder(Long id, LocalDateTime createTime) {
        PurchaseOrder order = new PurchaseOrder(USER_ID, 1L, 1L, 2, new BigDecimal("198.00"));
        order.assignId(id);
        order.assignCreateTime(createTime);
        return order;
    }
}
