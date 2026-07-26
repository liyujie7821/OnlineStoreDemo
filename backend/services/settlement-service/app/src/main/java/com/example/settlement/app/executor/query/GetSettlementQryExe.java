package com.example.settlement.app.executor.query;

import com.example.settlement.app.assembler.SettlementAssembler;
import com.example.settlement.client.dto.SettlementResponse;
import com.example.settlement.client.dto.query.GetSettlementQry;
import com.example.settlement.domain.gateway.DailySettlementGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 查询日结算 QryExe */
@Component
@RequiredArgsConstructor
public class GetSettlementQryExe {

    private final DailySettlementGateway dailySettlementGateway;
    private final SettlementAssembler settlementAssembler;

    public SettlementResponse execute(GetSettlementQry qry) {
        return dailySettlementGateway.find(qry.getMerchantId(), qry.getDate())
                .map(settlementAssembler::toResponse)
                .orElse(settlementAssembler.toNotRunStub(qry.getMerchantId(), qry.getDate()));
    }
}
