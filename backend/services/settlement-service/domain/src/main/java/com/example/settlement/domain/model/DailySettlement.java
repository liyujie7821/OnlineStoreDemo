package com.example.settlement.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 聚合根：日结算记录。
 * <p>
 * 记录某商户在指定日期的销售总额、账户余额及对账结果。
 * </p>
 */
@Getter
public class DailySettlement {

    /** 结算记录 ID（持久化后由网关回填） */
    private Long id;

    /** 商户 ID */
    private final Long merchantId;

    /** 结算日期 */
    private final LocalDate settlementDate;

    /** 当日已支付订单销售总额 */
    private BigDecimal soldAmount;

    /** 结算时商户账户余额 */
    private BigDecimal accountBalance;

    /** 销售额与余额是否一致 */
    private boolean matched;

    /** 当前结算状态 */
    private SettlementStatus status;

    /**
     * 创建新的日结算记录（初始金额为 0，状态为 PENDING）。
     *
     * @param merchantId     商户 ID
     * @param settlementDate 结算日期
     */
    public DailySettlement(Long merchantId, LocalDate settlementDate) {
        this.merchantId = merchantId;
        this.settlementDate = settlementDate;
        this.soldAmount = BigDecimal.ZERO;
        this.accountBalance = BigDecimal.ZERO;
        this.matched = false;
        this.status = SettlementStatus.PENDING;
    }

    /**
     * 分配持久化后的主键 ID。
     *
     * @param id 数据库主键
     */
    public void assignId(Long id) {
        this.id = id;
    }

    /**
     * 执行对账：比对当日订单销售额与当日商户入账流水是否一致。
     *
     * @param soldAmount         当日已支付订单销售总额
     * @param accountBalance     结算时商户账户余额快照
     * @param dailyCreditedAmount 当日商户收款流水合计
     */
    public void reconcile(BigDecimal soldAmount, BigDecimal accountBalance, BigDecimal dailyCreditedAmount) {
        this.soldAmount = soldAmount;
        this.accountBalance = accountBalance;
        this.matched = soldAmount.compareTo(dailyCreditedAmount) == 0;
        this.status = matched ? SettlementStatus.MATCHED : SettlementStatus.MISMATCH;
    }

    /**
     * 从持久化记录还原聚合状态（查询路径使用，不重新对账）。
     */
    public void restore(BigDecimal soldAmount, BigDecimal accountBalance, boolean matched, SettlementStatus status) {
        this.soldAmount = soldAmount;
        this.accountBalance = accountBalance;
        this.matched = matched;
        this.status = status;
    }

    /**
     * 结算状态枚举。
     */
    public enum SettlementStatus {
        /** 待对账或处理中 */
        PENDING,
        /** 对账一致 */
        MATCHED,
        /** 对账不一致 */
        MISMATCH
    }
}
