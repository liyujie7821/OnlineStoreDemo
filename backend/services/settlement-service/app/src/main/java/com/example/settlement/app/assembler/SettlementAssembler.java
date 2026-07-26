package com.example.settlement.app.assembler;

import com.example.settlement.client.dto.SettlementResponse;
import com.example.settlement.domain.model.DailySettlement;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 结算 Client DTO 组装器 */
@Component
public class SettlementAssembler {

    public SettlementResponse toResponse(DailySettlement settlement) {
        return SettlementResponse.builder()
                .merchantId(settlement.getMerchantId())
                .settlementDate(settlement.getSettlementDate())
                .soldAmount(settlement.getSoldAmount())
                .accountBalance(settlement.getAccountBalance())
                .matched(settlement.isMatched())
                .status(settlement.getStatus().name())
                .stub(false)
                .build();
    }

    public SettlementResponse toNotRunStub(Long merchantId, LocalDate date) {
        return SettlementResponse.builder()
                .merchantId(merchantId)
                .settlementDate(date)
                .soldAmount(BigDecimal.ZERO)
                .accountBalance(BigDecimal.ZERO)
                .matched(false)
                .status("NOT_RUN")
                .stub(true)
                .build();
    }
}
