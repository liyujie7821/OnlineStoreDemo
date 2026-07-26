package com.example.account.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.account.infrastructure.po.IdempotencyRecordPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 幂等记录 MyBatis Mapper。
 */
@Mapper
public interface IdempotencyRecordMapper extends BaseMapper<IdempotencyRecordPO> {
}
