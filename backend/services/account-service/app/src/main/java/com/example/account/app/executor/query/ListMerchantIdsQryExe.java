package com.example.account.app.executor.query;

import com.example.account.domain.gateway.MerchantAccountGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/** 查询全部商户 ID QryExe */
@Component
@RequiredArgsConstructor
public class ListMerchantIdsQryExe {

    private final MerchantAccountGateway merchantAccountGateway;

    public List<Long> execute() {
        return merchantAccountGateway.listAllMerchantIds();
    }
}
