package com.example.order.app.executor.query;

import com.example.order.infrastructure.mapper.PurchaseOrderMapper;
import com.example.order.infrastructure.po.PurchaseOrderPO;
import com.example.order.client.dto.query.SumPaidAmountQry;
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

/**
 * {@link SumPaidAmountQryExe} 单元测试。
 */
@ExtendWith(MockitoExtension.class)
class SumPaidAmountQryExeTest {

    @Mock
    private PurchaseOrderMapper purchaseOrderMapper;

    @InjectMocks
    private SumPaidAmountQryExe sumPaidAmountQryExe;

    /** 汇总指定日期内已支付订单总金额 */
    @Test
    void execute_sumsPaidOrdersOnDate() {
        LocalDate date = LocalDate.of(2026, 7, 24);
        PurchaseOrderPO order1 = paidOrder(new BigDecimal("99.00"), date.atTime(10, 0));
        PurchaseOrderPO order2 = paidOrder(new BigDecimal("198.00"), date.atTime(15, 30));
        when(purchaseOrderMapper.selectList(any())).thenReturn(List.of(order1, order2));

        BigDecimal total = sumPaidAmountQryExe.execute(
                SumPaidAmountQry.builder().merchantId(1L).date(date).build());

        assertEquals(new BigDecimal("297.00"), total);
    }

    /** 当日无已支付订单时应返回 0 */
    @Test
    void execute_whenNoOrders_returnsZero() {
        when(purchaseOrderMapper.selectList(any())).thenReturn(List.of());

        BigDecimal total = sumPaidAmountQryExe.execute(
                SumPaidAmountQry.builder().merchantId(1L).date(LocalDate.of(2026, 7, 24)).build());

        assertEquals(BigDecimal.ZERO, total);
    }

    private PurchaseOrderPO paidOrder(BigDecimal amount, LocalDateTime createTime) {
        PurchaseOrderPO po = new PurchaseOrderPO();
        po.setMerchantId(1L);
        po.setTotalAmount(amount);
        po.setStatus("PAID");
        po.setCreateTime(createTime);
        return po;
    }
}
