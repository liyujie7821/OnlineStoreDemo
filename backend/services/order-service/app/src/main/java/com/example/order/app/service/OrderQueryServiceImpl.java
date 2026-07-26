package com.example.order.app.service;

import com.example.order.app.executor.query.SumPaidAmountQryExe;
import com.example.order.client.api.OrderQueryServiceI;
import com.example.order.client.dto.query.SumPaidAmountQry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 订单查询服务实现（COLA 薄门面，委托 QryExe 执行）。
 */
@Service
@RequiredArgsConstructor
public class OrderQueryServiceImpl implements OrderQueryServiceI {

    private final SumPaidAmountQryExe sumPaidAmountQryExe;

    @Override
    public BigDecimal sumPaidAmount(SumPaidAmountQry qry) {
        return sumPaidAmountQryExe.execute(qry);
    }
}
