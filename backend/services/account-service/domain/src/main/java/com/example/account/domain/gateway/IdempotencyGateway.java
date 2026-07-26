package com.example.account.domain.gateway;

import java.util.Optional;

/**
 * 幂等记录仓储网关接口。
 * <p>
 * 基于数据库唯一约束保证幂等键只被成功处理一次，结果持久化后可安全重放。
 * </p>
 */
public interface IdempotencyGateway {

    /**
     * 根据幂等键查询已存在的记录。
     *
     * @param idempotencyKey 幂等键
     * @return 业务结果 JSON；记录不存在时返回空
     */
    Optional<String> findResult(String idempotencyKey);

    /**
     * 判断指定幂等键是否仍在处理中（已占位但尚未写入结果）。
     *
     * @param idempotencyKey 幂等键
     * @return {@code true} 表示处理中
     */
    boolean isProcessing(String idempotencyKey);

    /**
     * 占位一条待处理的幂等记录。
     *
     * @param idempotencyKey 幂等键
     * @param bizType        业务类型
     */
    void markPending(String idempotencyKey, String bizType);

    /**
     * 写入幂等处理结果。
     *
     * @param idempotencyKey 幂等键
     * @param bizResult      结果 JSON
     */
    void saveResult(String idempotencyKey, String bizResult);
}
