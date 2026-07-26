package com.example.account.app.executor.query;

import com.example.account.app.assembler.WalletAssembler;
import com.example.account.client.dto.WalletResponse;
import com.example.account.client.dto.query.GetUserWalletQry;
import com.example.account.domain.gateway.UserAccountGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** 查询用户钱包 QryExe */
@Component
@RequiredArgsConstructor
public class GetUserWalletQryExe {

    private final UserAccountGateway userAccountGateway;
    private final WalletAssembler walletAssembler;

    public WalletResponse execute(GetUserWalletQry qry) {
        return userAccountGateway.findByUserId(qry.getUserId())
                .map(a -> walletAssembler.toUserWalletResponse(qry.getUserId(), a.getBalance().getAmount(), a.getBalance().getCurrency(), false))
                .orElse(walletAssembler.toUserWalletResponse(qry.getUserId(), BigDecimal.ZERO, "CNY", true));
    }
}
