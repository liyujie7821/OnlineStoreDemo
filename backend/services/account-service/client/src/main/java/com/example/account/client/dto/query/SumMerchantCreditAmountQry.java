package com.example.account.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/** 汇总商户某日收款流水金额 */
@Data
@Builder
public class SumMerchantCreditAmountQry {

    @NotNull
    private Long merchantId;

    @NotNull
    private LocalDate date;
}
