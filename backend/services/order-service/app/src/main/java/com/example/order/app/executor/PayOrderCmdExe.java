package com.example.order.app.executor;

import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import com.example.common.core.lock.JvmLock;
import com.example.inventory.client.api.StockQueryServiceI;
import com.example.inventory.client.dto.query.GetStockQuantityQry;
import com.example.order.app.assembler.OrderAssembler;
import com.example.order.app.service.PaymentOrchestrator;
import com.example.order.client.dto.OrderResponse;
import com.example.order.client.dto.command.PayOrderCmd;
import com.example.order.domain.gateway.PurchaseOrderGateway;
import com.example.order.domain.model.PurchaseOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 支付待付款订单命令执行器 */
@Component
@RequiredArgsConstructor
public class PayOrderCmdExe {

    private final PurchaseOrderGateway purchaseOrderGateway;
    private final PaymentOrchestrator paymentOrchestrator;
    private final StockQueryServiceI stockQueryService;
    private final OrderAssembler orderAssembler;
    private final JvmLock jvmLock;

    @Transactional(rollbackFor = Exception.class)
    public OrderResponse execute(PayOrderCmd cmd) {
        if (cmd.getOrderId() == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "订单 ID 不能为空");
        }
        PurchaseOrder order = purchaseOrderGateway.findById(cmd.getOrderId())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND.getCode(), "订单不存在"));
        if (!order.getUserId().equals(cmd.getUserId())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "无权支付此订单");
        }
        String lockKey = "stock:" + order.getMerchantId() + ":" + order.getSkuId();
        return jvmLock.executeWithLock(lockKey, 3000, () -> doPay(order));
    }

    private OrderResponse doPay(PurchaseOrder order) {
        if (!order.isPending()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "订单状态不可支付");
        }
        if (orderAssembler.isExpired(order)) {
            order.cancel();
            purchaseOrderGateway.update(order);
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "订单已超时取消，请重新下单");
        }

        GetStockQuantityQry qtyQry = new GetStockQuantityQry();
        qtyQry.setMerchantId(order.getMerchantId());
        qtyQry.setSkuId(order.getSkuId());
        int stock = stockQueryService.getStockQuantity(qtyQry);
        if (stock < order.getQuantity()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "库存不足");
        }

        paymentOrchestrator.settle(order);
        order.pay();
        purchaseOrderGateway.update(order);
        return orderAssembler.toResponse(order, false);
    }
}
