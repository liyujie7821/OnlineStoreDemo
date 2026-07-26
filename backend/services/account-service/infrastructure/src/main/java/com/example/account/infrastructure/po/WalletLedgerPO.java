package com.example.account.infrastructure.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包流水持久化对象。
 * <p>
 * 对应数据库表 {@code wallet_ledger}，记录用户与商家的余额变动明细。
 * </p>
 */
@Data
@TableName("wallet_ledger")
public class WalletLedgerPO {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 账户归属类型：USER 或 MERCHANT */
    private String ownerType;

    /** 归属主体 ID（用户 ID 或商家 ID） */
    private Long ownerId;

    /** 变动类型，如 RECHARGE、DEBIT、CREDIT */
    private String changeType;

    /** 变动金额（扣款为负数） */
    private BigDecimal amount;

    /** 变动后余额 */
    private BigDecimal balanceAfter;

    /** 币种 */
    private String currency;

    /** 关联业务单号 */
    private String bizRef;

    /** 备注说明 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
