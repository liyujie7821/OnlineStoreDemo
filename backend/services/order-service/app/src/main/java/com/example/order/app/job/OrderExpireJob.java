package com.example.order.app.job;

import com.example.order.client.api.OrderServiceI;
import com.example.order.client.dto.command.CancelExpiredOrdersCmd;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 待付款订单超时取消定时任务。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "order.expire-job.enabled", havingValue = "true", matchIfMissing = true)
public class OrderExpireJob {

    private final OrderServiceI orderService;

    @Scheduled(fixedDelayString = "${order.expire-job.fixed-delay-ms:60000}")
    public void cancelExpiredOrders() {
        int count = orderService.cancelExpiredOrders(new CancelExpiredOrdersCmd());
        if (count > 0) {
            log.info("[OrderExpire] cancelled {} expired pending orders", count);
        }
    }
}
