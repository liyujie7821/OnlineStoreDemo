package com.example.order.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.order.infrastructure.po.PurchaseOrderPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购订单 MyBatis-Plus Mapper。
 * <p>
 * 继承 {@link BaseMapper} 提供基础的 CRUD 能力，对应表 {@code purchase_order}。
 * </p>
 */
@Mapper
public interface PurchaseOrderMapper extends BaseMapper<PurchaseOrderPO> {
}
