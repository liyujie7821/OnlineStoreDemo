package com.example.inventory.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.inventory.infrastructure.po.StockLedgerPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存流水 MyBatis-Plus Mapper。
 * <p>
 * 提供 {@code stock_ledger} 表的基础 CRUD 操作。
 * </p>
 */
@Mapper
public interface StockLedgerMapper extends BaseMapper<StockLedgerPO> {
}
