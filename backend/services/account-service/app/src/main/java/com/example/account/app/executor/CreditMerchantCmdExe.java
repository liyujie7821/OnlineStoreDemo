package com.example.account.app.executor;

import com.example.account.app.support.WalletLedgerSupport;
import com.example.account.domain.gateway.MerchantAccountGateway;
import com.example.account.domain.model.MerchantAccount;
import com.example.account.domain.model.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 商家入账命令执行器（内部调用）。
 */
@Component
@RequiredArgsConstructor
public class CreditMerchantCmdExe {

    private final MerchantAccountGateway merchantAccountGateway;
    private final WalletLedgerSupport walletLedgerSupport;

    /**
     * 商家入账；{@code bizRef} 已存在则幂等跳过。
     */
    @Transactional(rollbackFor = Exception.class)
    public void execute(Long merchantId, BigDecimal amount, String reason, String bizRef) {
        if (walletLedgerSupport.isLedgerProcessed(WalletLedgerSupport.OWNER_MERCHANT, merchantId, bizRef)) {
            return;
        }
        MerchantAccount account = merchantAccountGateway.findByMerchantIdForUpdate(merchantId)
                .orElse(new MerchantAccount(merchantId, Money.cny(BigDecimal.ZERO)));
        account.credit(Money.cny(amount));
        merchantAccountGateway.save(account);
        walletLedgerSupport.insertLedger(WalletLedgerSupport.OWNER_MERCHANT, merchantId, "CREDIT", amount,
                account.getBalance().getAmount(), "CNY", bizRef, reason);
    }
}
