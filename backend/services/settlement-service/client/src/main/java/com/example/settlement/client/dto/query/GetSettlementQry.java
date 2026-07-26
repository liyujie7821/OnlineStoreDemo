package com.example.settlement.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/** 查询日结算结果 */
@Data
@Builder
public class GetSettlementQry {

    @NotNull
    private Long merchantId;

    @NotNull
    private LocalDate date;
}
