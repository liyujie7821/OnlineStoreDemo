package com.example.settlement.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.settlement.infrastructure.po.DailySettlementPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 日结算 MyBatis-Plus Mapper。
 * <p>
 * 继承 {@link BaseMapper} 提供基础的 CRUD 能力，对应表 {@code daily_settlement}。
 * </p>
 */
@Mapper
public interface DailySettlementMapper extends BaseMapper<DailySettlementPO> {
}
