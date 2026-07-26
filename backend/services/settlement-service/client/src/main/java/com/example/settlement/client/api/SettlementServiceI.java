package com.example.settlement.client.api;

import com.example.settlement.client.dto.SettlementResponse;
import com.example.settlement.client.dto.command.RunDailySettlementCmd;

/** 结算写操作服务接口（COLA Client API） */
public interface SettlementServiceI {

    SettlementResponse runDailySettlement(RunDailySettlementCmd cmd);
}
