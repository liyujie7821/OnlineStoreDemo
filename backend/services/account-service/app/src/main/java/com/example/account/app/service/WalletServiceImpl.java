package com.example.account.app.service;

import com.example.account.app.executor.RechargeCmdExe;
import com.example.account.app.executor.SettleOrderPaymentCmdExe;
import com.example.account.client.api.WalletServiceI;
import com.example.account.client.dto.WalletResponse;
import com.example.account.client.dto.command.RechargeCmd;
import com.example.account.client.dto.command.SettleOrderPaymentCmd;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 钱包写操作服务实现（COLA 薄门面）。
 */
@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletServiceI {

    private final RechargeCmdExe rechargeCmdExe;
    private final SettleOrderPaymentCmdExe settleOrderPaymentCmdExe;

    @Override
    public WalletResponse recharge(RechargeCmd cmd) {
        return rechargeCmdExe.execute(cmd);
    }

    @Override
    public void settleOrderPayment(SettleOrderPaymentCmd cmd) {
        settleOrderPaymentCmdExe.execute(cmd);
    }
}
