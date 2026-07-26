package com.example.order.app.executor;

import com.example.order.client.dto.command.CancelExpiredOrdersCmd;
import com.example.order.domain.gateway.PurchaseOrderGateway;
import com.example.order.domain.model.PurchaseOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 取消超时待付款订单命令执行器。
 */
@Component
@RequiredArgsConstructor
public class CancelExpiredOrdersCmdExe {

    private final PurchaseOrderGateway purchaseOrderGateway;

    @Value("${order.payment.timeout-minutes:10}")
    private int paymentTimeoutMinutes;

    /**
     * 扫描并取消超时未付款订单。
     *
     * @param cmd 占位命令（无参）
     * @return 本次取消的订单数
     */
    @Transactional
    public int execute(CancelExpiredOrdersCmd cmd) {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(paymentTimeoutMinutes);
        List<PurchaseOrder> expired = purchaseOrderGateway.findPendingCreatedBefore(deadline);
        int count = 0;
        for (PurchaseOrder order : expired) {
            if (!order.isPending()) {
                continue;
            }
            order.cancel();
            purchaseOrderGateway.update(order);
            count++;
        }
        return count;
    }
}
