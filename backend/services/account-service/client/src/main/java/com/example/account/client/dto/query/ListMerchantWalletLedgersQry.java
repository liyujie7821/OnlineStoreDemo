package com.example.account.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 查询商家钱包流水 */
@Data
public class ListMerchantWalletLedgersQry {
    @NotNull
    private Long merchantId;
}
