package com.example.account.domain.gateway;

import com.example.account.domain.model.UserAccount;

import java.util.Optional;

/**
 * 用户账户仓储网关接口。
 */
public interface UserAccountGateway {

    /**
     * 根据用户 ID 查询账户（无锁，仅供读场景）。
     */
    Optional<UserAccount> findByUserId(Long userId);

    /**
     * 根据用户 ID 查询账户并加行级悲观锁（须在事务内调用，供余额变更使用）。
     */
    Optional<UserAccount> findByUserIdForUpdate(Long userId);

    /**
     * 保存账户余额：先 {@code SELECT FOR UPDATE}，不存在则插入，存在则更新。
     */
    void save(UserAccount account);
}
