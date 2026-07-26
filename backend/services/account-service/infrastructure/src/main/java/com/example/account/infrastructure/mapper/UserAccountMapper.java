package com.example.account.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.account.infrastructure.po.UserAccountPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户账户 MyBatis-Plus Mapper。
 */
@Mapper
public interface UserAccountMapper extends BaseMapper<UserAccountPO> {

    /**
     * 按用户 ID 查询并加悲观锁（须在事务内调用）。
     *
     * @param userId 用户 ID
     * @return 账户 PO，不存在时返回 null
     */
    @Select("SELECT * FROM user_account WHERE user_id = #{userId} FOR UPDATE")
    UserAccountPO selectByUserIdForUpdate(@Param("userId") Long userId);
}
