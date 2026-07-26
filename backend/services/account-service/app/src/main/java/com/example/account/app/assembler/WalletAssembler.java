package com.example.account.app.assembler;

import com.example.account.client.dto.MerchantWalletResponse;
import com.example.account.client.dto.WalletResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 钱包 Client DTO 组装器。
 */
@Component
public class WalletAssembler {

    public WalletResponse toUserWalletResponse(Long userId, BigDecimal balance, String currency, boolean stub) {
        return WalletResponse.builder()
                .userId(userId)
                .balance(balance)
                .currency(currency)
                .stub(stub)
                .build();
    }

    public MerchantWalletResponse toMerchantWalletResponse(Long merchantId, BigDecimal balance, String currency, boolean stub) {
        return MerchantWalletResponse.builder()
                .merchantId(merchantId)
                .balance(balance)
                .currency(currency)
                .stub(stub)
                .build();
    }
}
