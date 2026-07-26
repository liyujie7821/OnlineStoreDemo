package com.example.settlement.client.dto.command;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/** 执行日结算命令 */
@Data
@Builder
public class RunDailySettlementCmd {

    @NotNull
    private Long merchantId;

    @NotNull
    private LocalDate date;
}
