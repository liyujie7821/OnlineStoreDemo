package com.example.inventory.infrastructure.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商家库存持久化对象。
 * <p>
 * 对应数据库表 {@code merchant_stock}。
 * </p>
 */
@Data
@TableName("merchant_stock")
public class MerchantStockPO {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商家 ID */
    private Long merchantId;

    /** SKU ID */
    private Long skuId;

    /** 当前库存数量 */
    private Integer quantity;

    /** 乐观锁版本号 */
    @Version
    private Integer version;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
