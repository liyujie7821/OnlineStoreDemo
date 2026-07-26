package com.example.order.app.executor;

import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import com.example.inventory.client.api.StockQueryServiceI;
import com.example.inventory.client.dto.query.GetSkuPriceQry;
import com.example.inventory.client.dto.query.GetStockQuantityQry;
import com.example.order.app.assembler.OrderAssembler;
import com.example.order.client.dto.OrderResponse;
import com.example.order.client.dto.command.CreateOrderCmd;
import com.example.order.domain.gateway.PurchaseOrderGateway;
import com.example.order.domain.model.PurchaseOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** 创建待付款订单命令执行器 */
@Component
@RequiredArgsConstructor
public class CreateOrderCmdExe {

    private final PurchaseOrderGateway purchaseOrderGateway;
    private final StockQueryServiceI stockQueryService;
    private final OrderAssembler orderAssembler;

    @Transactional
    public OrderResponse execute(CreateOrderCmd cmd) {
        GetSkuPriceQry priceQry = new GetSkuPriceQry();
        priceQry.setMerchantId(cmd.getMerchantId());
        priceQry.setSkuId(cmd.getSkuId());
        BigDecimal unitPrice = stockQueryService.getSkuPrice(priceQry);
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "SKU 价格无效");
        }

        GetStockQuantityQry qtyQry = new GetStockQuantityQry();
        qtyQry.setMerchantId(cmd.getMerchantId());
        qtyQry.setSkuId(cmd.getSkuId());
        int stock = stockQueryService.getStockQuantity(qtyQry);
        if (stock < cmd.getQuantity()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "库存不足");
        }

        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(cmd.getQuantity()));
        PurchaseOrder order = new PurchaseOrder(
                cmd.getUserId(), cmd.getMerchantId(), cmd.getSkuId(), cmd.getQuantity(), total);
        purchaseOrderGateway.save(order);
        return orderAssembler.toResponse(order, false);
    }
}
