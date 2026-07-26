package com.example.inventory.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.inventory.infrastructure.po.MerchantStockPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商家库存 MyBatis-Plus Mapper。
 * <p>
 * 提供 {@code merchant_stock} 表的基础 CRUD 操作。
 * </p>
 */
@Mapper
public interface MerchantStockMapper extends BaseMapper<MerchantStockPO> {
}
