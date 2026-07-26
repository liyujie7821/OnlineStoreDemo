package com.example.account.infrastructure.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商家账户持久化对象。
 * <p>
 * 对应数据库表 {@code merchant_account}。
 * </p>
 */
@Data
@TableName("merchant_account")
public class MerchantAccountPO {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商家 ID */
    private Long merchantId;

    /** 账户余额 */
    private BigDecimal balance;

    /** 币种 */
    private String currency;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
