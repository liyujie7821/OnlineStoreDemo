package com.example.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * SKU 持久化对象。
 * <p>
 * 对应数据库表 {@code sku}，存储商品 SKU 基本信息。
 * </p>
 */
@Data
@TableName("sku")
public class SkuPO {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属商家 ID */
    private Long merchantId;

    /** SKU 名称 */
    private String name;

    /** 单价 */
    private BigDecimal price;

    /** 状态，如上架/下架 */
    private String status;
}
