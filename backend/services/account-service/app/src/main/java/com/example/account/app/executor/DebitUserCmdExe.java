package com.example.account.app.executor;

import com.example.account.app.support.WalletLedgerSupport;
import com.example.account.domain.gateway.MerchantAccountGateway;
import com.example.account.domain.gateway.UserAccountGateway;
import com.example.account.domain.model.MerchantAccount;
import com.example.account.domain.model.Money;
import com.example.account.domain.model.UserAccount;
import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 用户扣款命令执行器（内部调用）。
 */
@Component
@RequiredArgsConstructor
public class DebitUserCmdExe {

    private final UserAccountGateway userAccountGateway;
    private final WalletLedgerSupport walletLedgerSupport;

    /**
     * 扣减用户余额；{@code bizRef} 已存在则幂等跳过。
     */
    @Transactional(rollbackFor = Exception.class)
    public void execute(Long userId, BigDecimal amount, String reason, String bizRef) {
        if (walletLedgerSupport.isLedgerProcessed(WalletLedgerSupport.OWNER_USER, userId, bizRef)) {
            return;
        }
        UserAccount account = userAccountGateway.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new BizException(ErrorCode.BAD_REQUEST.getCode(), "用户账户不存在"));
        try {
            account.debit(Money.cny(amount));
        } catch (IllegalStateException ex) {
            throw new BizException(ErrorCode.INSUFFICIENT_BALANCE.getCode(), "余额不足");
        }
        userAccountGateway.save(account);
        walletLedgerSupport.insertLedger(WalletLedgerSupport.OWNER_USER, userId, "DEBIT", amount.negate(),
                account.getBalance().getAmount(), "CNY", bizRef, reason);
    }
}
