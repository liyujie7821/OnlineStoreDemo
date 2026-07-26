package com.example.settlement.app.service;

import com.example.settlement.app.executor.RunDailySettlementCmdExe;
import com.example.settlement.client.api.SettlementServiceI;
import com.example.settlement.client.dto.SettlementResponse;
import com.example.settlement.client.dto.command.RunDailySettlementCmd;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 结算写操作服务实现（COLA 薄门面） */
@Service
@RequiredArgsConstructor
public class SettlementServiceImpl implements SettlementServiceI {

    private final RunDailySettlementCmdExe runDailySettlementCmdExe;

    @Override
    public SettlementResponse runDailySettlement(RunDailySettlementCmd cmd) {
        return runDailySettlementCmdExe.execute(cmd);
    }
}
