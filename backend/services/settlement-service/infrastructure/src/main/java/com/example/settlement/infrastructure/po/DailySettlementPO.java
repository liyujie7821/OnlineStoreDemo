package com.example.settlement.infrastructure.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 日结算持久化对象（PO）。
 * <p>
 * 与数据库表 {@code daily_settlement} 一一映射，供 MyBatis-Plus 读写使用。
 * </p>
 */
@Data
@TableName("daily_settlement")
public class DailySettlementPO {

    /** 主键 ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商户 ID */
    private Long merchantId;

    /** 结算日期 */
    private LocalDate settlementDate;

    /** 当日已支付订单销售总额 */
    private BigDecimal soldAmount;

    /** 结算时商户账户余额 */
    private BigDecimal accountBalance;

    /** 销售额与余额是否一致 */
    private Boolean matched;

    /** 结算状态（如 PENDING、MATCHED、MISMATCH） */
    private String status;

    /** 乐观锁版本号 */
    @Version
    private Integer version;

    /** 记录创建时间 */
    private LocalDateTime createTime;
}
