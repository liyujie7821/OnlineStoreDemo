package com.example.order.adapter.web;

import com.example.common.core.result.Result;
import com.example.order.client.api.OrderServiceI;
import com.example.order.client.dto.OrderResponse;
import com.example.order.client.dto.command.CreateOrderCmd;
import com.example.order.client.dto.command.PayOrderCmd;
import com.example.order.client.dto.query.GetOrderQry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单 REST 控制器。
 */
@Tag(name = "订单", description = "创建待付款订单、查询详情、支付订单")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderServiceI orderService;

    @Operation(summary = "创建待付款订单", description = "校验价格与库存后落单，不立即扣款、不减库存")
    @PostMapping
    public Result<OrderResponse> create(@Valid @RequestBody CreateOrderCmd cmd) {
        return Result.ok(orderService.createOrder(cmd));
    }

    @Operation(summary = "查询订单详情", description = "根据订单 ID 查询订单信息")
    @GetMapping("/{orderId}")
    public Result<OrderResponse> get(
            @Parameter(description = "订单 ID", required = true, example = "1")
            @PathVariable Long orderId) {
        GetOrderQry qry = new GetOrderQry();
        qry.setOrderId(orderId);
        return Result.ok(orderService.getOrder(qry));
    }

    @Operation(summary = "支付订单", description = "对待付款订单执行扣款、商家入账、减库存")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "支付成功"),
            @ApiResponse(responseCode = "422", description = "余额不足（INSUFFICIENT_BALANCE）、库存不足或订单状态不可支付")
    })
    @PostMapping("/{orderId}/pay")
    public Result<OrderResponse> pay(
            @Parameter(description = "订单 ID", required = true, example = "1")
            @PathVariable Long orderId,
            @Valid @RequestBody PayOrderCmd cmd) {
        cmd.setOrderId(orderId);
        return Result.ok(orderService.payOrder(cmd));
    }
}
