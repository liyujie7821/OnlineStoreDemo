package com.example.order.client.api;

import com.example.order.client.dto.query.SumPaidAmountQry;

import java.math.BigDecimal;

/**
 * 订单查询服务接口（COLA Client API，供结算等 BC 调用）。
 */
public interface OrderQueryServiceI {

    /** 统计指定商户在某日已支付订单总金额 */
    BigDecimal sumPaidAmount(SumPaidAmountQry qry);
}
