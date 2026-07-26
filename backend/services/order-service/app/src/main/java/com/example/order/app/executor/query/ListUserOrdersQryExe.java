package com.example.order.app.executor.query;

import com.example.order.app.assembler.OrderAssembler;
import com.example.order.client.dto.OrderResponse;
import com.example.order.client.dto.query.ListUserOrdersQry;
import com.example.order.domain.gateway.PurchaseOrderGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 查询用户订单列表查询执行器。
 */
@Component
@RequiredArgsConstructor
public class ListUserOrdersQryExe {

    private final PurchaseOrderGateway purchaseOrderGateway;
    private final OrderAssembler orderAssembler;

    /**
     * 查询指定用户的全部订单。
     *
     * @param qry 查询条件
     * @return 订单列表
     */
    public List<OrderResponse> execute(ListUserOrdersQry qry) {
        return purchaseOrderGateway.findByUserId(qry.getUserId()).stream()
                .map(o -> orderAssembler.toResponse(o, false))
                .toList();
    }
}
