package com.example.settlement.client.api;

import com.example.settlement.client.dto.SettlementResponse;
import com.example.settlement.client.dto.query.GetSettlementQry;

/** 结算读操作服务接口（COLA Client API） */
public interface SettlementQueryServiceI {

    SettlementResponse getSettlement(GetSettlementQry qry);
}
