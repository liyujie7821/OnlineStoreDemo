package com.example.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 库存流水持久化对象。
 * <p>
 * 对应数据库表 {@code stock_ledger}，记录库存变动明细。
 * </p>
 */
@Data
@TableName("stock_ledger")
public class StockLedgerPO {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商家 ID */
    private Long merchantId;

    /** SKU ID */
    private Long skuId;

    /** 变动数量（出库为负数） */
    private Integer delta;

    /** 变动后库存数量 */
    private Integer quantityAfter;

    /** 变动原因，如 ADD、DEDUCT */
    private String reason;

    /** 关联业务单号 */
    private String bizRef;

    /** 创建时间 */
    private LocalDateTime createTime;
}
