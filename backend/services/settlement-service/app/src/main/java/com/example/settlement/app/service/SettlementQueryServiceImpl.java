package com.example.settlement.app.service;

import com.example.settlement.app.executor.query.GetSettlementQryExe;
import com.example.settlement.client.api.SettlementQueryServiceI;
import com.example.settlement.client.dto.SettlementResponse;
import com.example.settlement.client.dto.query.GetSettlementQry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 结算读操作服务实现（COLA 薄门面） */
@Service
@RequiredArgsConstructor
public class SettlementQueryServiceImpl implements SettlementQueryServiceI {

    private final GetSettlementQryExe getSettlementQryExe;

    @Override
    public SettlementResponse getSettlement(GetSettlementQry qry) {
        return getSettlementQryExe.execute(qry);
    }
}
