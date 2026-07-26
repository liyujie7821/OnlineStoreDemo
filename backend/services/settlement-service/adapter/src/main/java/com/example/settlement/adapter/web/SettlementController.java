package com.example.settlement.adapter.web;

import com.example.common.core.result.Result;
import com.example.settlement.client.api.SettlementQueryServiceI;
import com.example.settlement.client.api.SettlementServiceI;
import com.example.settlement.client.dto.SettlementResponse;
import com.example.settlement.client.dto.command.RunDailySettlementCmd;
import com.example.settlement.client.dto.query.GetSettlementQry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/** 结算 REST 控制器 */
@Tag(name = "日结算", description = "商户日结算查询与手动触发")
@RestController
@RequestMapping("/api/merchants/{merchantId}/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementServiceI settlementService;
    private final SettlementQueryServiceI settlementQueryService;

    @Operation(summary = "查询日结算结果")
    @GetMapping
    public Result<SettlementResponse> get(
            @PathVariable Long merchantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate queryDate = date != null ? date : LocalDate.now().minusDays(1);
        return Result.ok(settlementQueryService.getSettlement(
                GetSettlementQry.builder().merchantId(merchantId).date(queryDate).build()));
    }

    @Operation(summary = "手动执行日结算")
    @PostMapping("/run")
    public Result<SettlementResponse> run(
            @PathVariable Long merchantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate runDate = date != null ? date : LocalDate.now().minusDays(1);
        return Result.ok(settlementService.runDailySettlement(
                RunDailySettlementCmd.builder().merchantId(merchantId).date(runDate).build()));
    }
}
