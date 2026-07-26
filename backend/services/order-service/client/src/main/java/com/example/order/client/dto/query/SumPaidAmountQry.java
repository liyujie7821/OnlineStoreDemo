package com.example.order.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/**
 * 汇总商户某日已支付订单金额。
 */
@Data
@Builder
public class SumPaidAmountQry {

    @NotNull
    private Long merchantId;

    @NotNull
    private LocalDate date;
}
