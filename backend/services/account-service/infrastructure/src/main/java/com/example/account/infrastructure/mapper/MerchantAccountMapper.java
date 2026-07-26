package com.example.account.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.account.infrastructure.po.MerchantAccountPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 商家账户 MyBatis-Plus Mapper。
 */
@Mapper
public interface MerchantAccountMapper extends BaseMapper<MerchantAccountPO> {

    /**
     * 按商家 ID 查询并加悲观锁（须在事务内调用）。
     *
     * @param merchantId 商家 ID
     * @return 账户 PO，不存在时返回 null
     */
    @Select("SELECT * FROM merchant_account WHERE merchant_id = #{merchantId} FOR UPDATE")
    MerchantAccountPO selectByMerchantIdForUpdate(@Param("merchantId") Long merchantId);
}
