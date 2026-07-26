package com.example.common.core.persistence;

import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;

/**
 * 基于 {@code @Version} 乐观锁冲突的有限次重试。
 * <p>
 * 应用层 read-modify-write 遇 {@link ErrorCode#CONFLICT} 时重新加载并重试，作为 DB 乐观锁的兜底。
 * </p>
 */
public final class VersionedRetry {

    /** 默认最大重试次数 */
    public static final int DEFAULT_MAX_ATTEMPTS = 5;

    private VersionedRetry() {
    }

    /** 可重试的业务动作 */
    @FunctionalInterface
    public interface RetryableAction<T> {
        T execute();
    }

    /** 使用默认最大次数 {@link #DEFAULT_MAX_ATTEMPTS} 执行并重试 */
    public static <T> T execute(RetryableAction<T> action) {
        return execute(DEFAULT_MAX_ATTEMPTS, action);
    }

    /**
     * 遇 {@link ErrorCode#CONFLICT} 时重新加载并重试，超过次数仍失败则抛出冲突异常。
     */
    public static <T> T execute(int maxAttempts, RetryableAction<T> action) {
        BizException lastConflict = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return action.execute();
            } catch (BizException ex) {
                if (!ErrorCode.CONFLICT.getCode().equals(ex.getCode())) {
                    throw ex;
                }
                lastConflict = ex;
            }
        }
        throw lastConflict != null ? lastConflict : VersionedPersistence.conflict();
    }
}
