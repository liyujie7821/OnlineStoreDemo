package com.example.order.app.executor.query;

import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import com.example.order.app.assembler.OrderAssembler;
import com.example.order.client.dto.OrderResponse;
import com.example.order.client.dto.query.GetOrderQry;
import com.example.order.domain.gateway.PurchaseOrderGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 查询单个订单查询执行器。
 */
@Component
@RequiredArgsConstructor
public class GetOrderQryExe {

    private final PurchaseOrderGateway purchaseOrderGateway;
    private final OrderAssembler orderAssembler;

    /**
     * 根据订单 ID 查询订单详情。
     *
     * @param qry 查询条件
     * @return 订单响应
     */
    public OrderResponse execute(GetOrderQry qry) {
        return purchaseOrderGateway.findById(qry.getOrderId())
                .map(o -> orderAssembler.toResponse(o, false))
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND.getCode(), "订单不存在"));
    }
}
