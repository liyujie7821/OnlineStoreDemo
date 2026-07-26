package com.example.order.client.api;

import com.example.order.client.dto.OrderResponse;
import com.example.order.client.dto.command.CancelExpiredOrdersCmd;
import com.example.order.client.dto.command.CreateOrderCmd;
import com.example.order.client.dto.command.PayOrderCmd;
import com.example.order.client.dto.query.GetOrderQry;
import com.example.order.client.dto.query.ListUserOrdersQry;

import java.util.List;

/**
 * 订单应用服务接口（COLA Client API）。
 */
public interface OrderServiceI {

    /** 创建待付款订单 */
    OrderResponse createOrder(CreateOrderCmd cmd);

    /** 支付待付款订单 */
    OrderResponse payOrder(PayOrderCmd cmd);

    /** 根据 ID 查询订单 */
    OrderResponse getOrder(GetOrderQry qry);

    /** 查询用户订单列表 */
    List<OrderResponse> listUserOrders(ListUserOrdersQry qry);

    /** 取消超时未付款订单（定时任务） */
    int cancelExpiredOrders(CancelExpiredOrdersCmd cmd);
}
