package com.example.order.adapter.web;

import com.example.common.core.result.Result;
import com.example.order.client.api.OrderServiceI;
import com.example.order.client.dto.OrderResponse;
import com.example.order.client.dto.query.ListUserOrdersQry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户订单 REST 控制器。
 */
@Tag(name = "用户订单", description = "查询用户订单列表")
@RestController
@RequestMapping("/api/users/{userId}/orders")
@RequiredArgsConstructor
public class UserOrderController {

    private final OrderServiceI orderService;

    @Operation(summary = "查询用户订单列表", description = "返回指定用户的全部订单，含待付款、已支付、已取消")
    @GetMapping
    public Result<List<OrderResponse>> list(
            @Parameter(description = "用户 ID", required = true, example = "1")
            @PathVariable Long userId) {
        ListUserOrdersQry qry = new ListUserOrdersQry();
        qry.setUserId(userId);
        return Result.ok(orderService.listUserOrders(qry));
    }
}
