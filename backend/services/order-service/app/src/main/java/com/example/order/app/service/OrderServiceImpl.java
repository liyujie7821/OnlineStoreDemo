package com.example.order.app.service;

import com.example.order.app.executor.CancelExpiredOrdersCmdExe;
import com.example.order.app.executor.CreateOrderCmdExe;
import com.example.order.app.executor.PayOrderCmdExe;
import com.example.order.app.executor.query.GetOrderQryExe;
import com.example.order.app.executor.query.ListUserOrdersQryExe;
import com.example.order.client.api.OrderServiceI;
import com.example.order.client.dto.OrderResponse;
import com.example.order.client.dto.command.CancelExpiredOrdersCmd;
import com.example.order.client.dto.command.CreateOrderCmd;
import com.example.order.client.dto.command.PayOrderCmd;
import com.example.order.client.dto.query.GetOrderQry;
import com.example.order.client.dto.query.ListUserOrdersQry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 订单应用服务实现（COLA 薄门面，委托 CmdExe / QryExe 执行）。
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderServiceI {

    private final CreateOrderCmdExe createOrderCmdExe;
    private final PayOrderCmdExe payOrderCmdExe;
    private final GetOrderQryExe getOrderQryExe;
    private final ListUserOrdersQryExe listUserOrdersQryExe;
    private final CancelExpiredOrdersCmdExe cancelExpiredOrdersCmdExe;

    @Override
    public OrderResponse createOrder(CreateOrderCmd cmd) {
        return createOrderCmdExe.execute(cmd);
    }

    @Override
    public OrderResponse payOrder(PayOrderCmd cmd) {
        return payOrderCmdExe.execute(cmd);
    }

    @Override
    public OrderResponse getOrder(GetOrderQry qry) {
        return getOrderQryExe.execute(qry);
    }

    @Override
    public List<OrderResponse> listUserOrders(ListUserOrdersQry qry) {
        return listUserOrdersQryExe.execute(qry);
    }

    @Override
    public int cancelExpiredOrders(CancelExpiredOrdersCmd cmd) {
        return cancelExpiredOrdersCmdExe.execute(cmd);
    }
}
