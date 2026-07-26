package com.example.order.app.executor.query;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.order.client.dto.query.SumPaidAmountQry;
import com.example.order.infrastructure.mapper.PurchaseOrderMapper;
import com.example.order.infrastructure.po.PurchaseOrderPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 汇总商户某日已支付订单金额查询执行器。
 * <p>COLA 读路径：QryExe 可直接访问 Mapper，绕过 Domain 层以简化查询。</p>
 */
@Component
@RequiredArgsConstructor
public class SumPaidAmountQryExe {

    private final PurchaseOrderMapper purchaseOrderMapper;

    /**
     * 统计指定商户在某日已支付订单的总金额。
     *
     * @param qry 查询条件
     * @return 已支付订单金额合计
     */
    public BigDecimal execute(SumPaidAmountQry qry) {
        LocalDateTime start = qry.getDate().atStartOfDay();
        LocalDateTime end = qry.getDate().atTime(LocalTime.MAX);
        List<PurchaseOrderPO> orders = purchaseOrderMapper.selectList(
                Wrappers.<PurchaseOrderPO>lambdaQuery()
                        .eq(PurchaseOrderPO::getMerchantId, qry.getMerchantId())
                        .eq(PurchaseOrderPO::getStatus, "PAID")
                        .ge(PurchaseOrderPO::getCreateTime, start)
                        .le(PurchaseOrderPO::getCreateTime, end));
        return orders.stream()
                .map(PurchaseOrderPO::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
