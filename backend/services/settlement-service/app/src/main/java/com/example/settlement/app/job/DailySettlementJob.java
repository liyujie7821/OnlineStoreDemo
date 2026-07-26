package com.example.settlement.app.job;

import com.example.account.client.api.WalletQueryServiceI;
import com.example.settlement.client.api.SettlementServiceI;
import com.example.settlement.client.dto.command.RunDailySettlementCmd;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/** 日结算定时任务 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "settlement.job.enabled", havingValue = "true", matchIfMissing = true)
public class DailySettlementJob {

    private final SettlementServiceI settlementService;
    private final WalletQueryServiceI walletQueryService;

    @Scheduled(cron = "${settlement.job.cron:0 0 2 * * ?}")
    public void runForAllMerchants() {
        LocalDate date = LocalDate.now().minusDays(1);
        List<Long> merchantIds = walletQueryService.listMerchantIds();
        if (merchantIds.isEmpty()) {
            log.info("[Settlement] no merchants to settle on {}", date);
            return;
        }
        for (Long merchantId : merchantIds) {
            settlementService.runDailySettlement(
                    RunDailySettlementCmd.builder().merchantId(merchantId).date(date).build());
        }
    }
}
