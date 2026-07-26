package com.example.account.app.executor.query;

import com.example.account.app.assembler.WalletAssembler;
import com.example.account.client.dto.MerchantWalletResponse;
import com.example.account.client.dto.query.GetMerchantWalletQry;
import com.example.account.domain.gateway.MerchantAccountGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** 查询商家钱包 QryExe */
@Component
@RequiredArgsConstructor
public class GetMerchantWalletQryExe {

    private final MerchantAccountGateway merchantAccountGateway;
    private final WalletAssembler walletAssembler;

    public MerchantWalletResponse execute(GetMerchantWalletQry qry) {
        return merchantAccountGateway.findByMerchantId(qry.getMerchantId())
                .map(a -> walletAssembler.toMerchantWalletResponse(qry.getMerchantId(), a.getBalance().getAmount(), a.getBalance().getCurrency(), false))
                .orElse(walletAssembler.toMerchantWalletResponse(qry.getMerchantId(), BigDecimal.ZERO, "CNY", true));
    }
}
