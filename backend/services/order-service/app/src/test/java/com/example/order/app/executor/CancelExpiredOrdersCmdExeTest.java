package com.example.order.app.executor;

import com.example.order.client.dto.command.CancelExpiredOrdersCmd;
import com.example.order.domain.gateway.PurchaseOrderGateway;
import com.example.order.domain.model.OrderStatus;
import com.example.order.domain.model.PurchaseOrder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link CancelExpiredOrdersCmdExe} 单元测试。
 */
@ExtendWith(MockitoExtension.class)
class CancelExpiredOrdersCmdExeTest {

    @Mock
    private PurchaseOrderGateway purchaseOrderGateway;

    @InjectMocks
    private CancelExpiredOrdersCmdExe cancelExpiredOrdersCmdExe;

    /** 应取消超时待付款订单 */
    @Test
    void execute_cancelsPendingOrders() {
        ReflectionTestUtils.setField(cancelExpiredOrdersCmdExe, "paymentTimeoutMinutes", 10);
        PurchaseOrder expired = pendingOrder(1L, LocalDateTime.now().minusMinutes(11));
        when(purchaseOrderGateway.findPendingCreatedBefore(any())).thenReturn(List.of(expired));

        int count = cancelExpiredOrdersCmdExe.execute(new CancelExpiredOrdersCmd());

        assertEquals(1, count);
        assertEquals(OrderStatus.CANCELLED, expired.getStatus());
        verify(purchaseOrderGateway).update(expired);
    }

    private PurchaseOrder pendingOrder(Long id, LocalDateTime createTime) {
        PurchaseOrder order = new PurchaseOrder(1L, 1L, 1L, 2, new BigDecimal("198.00"));
        order.assignId(id);
        order.assignCreateTime(createTime);
        return order;
    }
}
