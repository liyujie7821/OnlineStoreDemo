package com.example.order.infrastructure.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购订单持久化对象（PO）。
 * <p>
 * 与数据库表 {@code purchase_order} 一一映射，供 MyBatis-Plus 读写使用。
 * </p>
 */
@Data
@TableName("purchase_order")
public class PurchaseOrderPO {

    /** 主键 ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 下单用户 ID */
    private Long userId;

    /** 商户 ID */
    private Long merchantId;

    /** 商品 SKU ID */
    private Long skuId;

    /** 购买数量 */
    private Integer quantity;

    /** 订单总金额 */
    private BigDecimal totalAmount;

    /** 订单状态（PENDING / PAID / CANCELLED） */
    private String status;

    /** 乐观锁版本号 */
    @Version
    private Integer version;

    /** 记录创建时间 */
    private LocalDateTime createTime;
}
