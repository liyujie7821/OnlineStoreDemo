package com.example.account.app.executor;

import com.example.account.client.dto.command.SettleOrderPaymentCmd;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 订单支付结算命令执行器：用户扣款 + 商家入账。
 */
@Component
@RequiredArgsConstructor
public class SettleOrderPaymentCmdExe {

    private final DebitUserCmdExe debitUserCmdExe;
    private final CreditMerchantCmdExe creditMerchantCmdExe;

    /**
     * 执行订单支付结算，两侧均以 {@code ORDER:{orderId}} 作为 bizRef 幂等。
     */
    @Transactional(rollbackFor = Exception.class)
    public void execute(SettleOrderPaymentCmd cmd) {
        String bizRef = "ORDER:" + cmd.getOrderId();
        debitUserCmdExe.execute(cmd.getUserId(), cmd.getAmount(), "订单支付", bizRef);
        creditMerchantCmdExe.execute(cmd.getMerchantId(), cmd.getAmount(), "订单收款", bizRef);
    }
}
