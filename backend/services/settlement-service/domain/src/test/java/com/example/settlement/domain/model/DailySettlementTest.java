package com.example.settlement.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link DailySettlement} 聚合根单元测试。
 */
class DailySettlementTest {

    private static final LocalDate DATE = LocalDate.of(2026, 7, 24);

    /** 销售额与余额一致时应标记 MATCHED */
    @Test
    void reconcile_whenMatched_setsMatchedStatus() {
        DailySettlement settlement = new DailySettlement(1L, DATE);
        settlement.reconcile(new BigDecimal("500.00"), new BigDecimal("500.00"), new BigDecimal("500.00"));
        assertTrue(settlement.isMatched());
        assertEquals(DailySettlement.SettlementStatus.MATCHED, settlement.getStatus());
    }

    /** 销售额与余额不一致时应标记 MISMATCH */
    @Test
    void reconcile_whenMismatch_setsMismatchStatus() {
        DailySettlement settlement = new DailySettlement(1L, DATE);
        settlement.reconcile(new BigDecimal("500.00"), new BigDecimal("900.00"), new BigDecimal("400.00"));
        assertFalse(settlement.isMatched());
        assertEquals(DailySettlement.SettlementStatus.MISMATCH, settlement.getStatus());
    }
}
