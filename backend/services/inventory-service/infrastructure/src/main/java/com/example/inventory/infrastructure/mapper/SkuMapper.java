package com.example.inventory.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.inventory.infrastructure.po.SkuPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * SKU MyBatis-Plus Mapper。
 * <p>
 * 提供 {@code sku} 表的基础 CRUD 操作。
 * </p>
 */
@Mapper
public interface SkuMapper extends BaseMapper<SkuPO> {
}
