package com.example.account.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 查询商家钱包 */
@Data
public class GetMerchantWalletQry {
    @NotNull
    private Long merchantId;
}
