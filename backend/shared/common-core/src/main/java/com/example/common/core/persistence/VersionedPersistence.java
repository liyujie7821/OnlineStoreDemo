package com.example.common.core.persistence;

import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;

/**
 * 乐观锁与插入幂等相关的持久化辅助工具。
 */
public final class VersionedPersistence {

    private VersionedPersistence() {
    }

    /**
     * 判断是否为唯一键冲突（并发重复插入）。
     */
    public static boolean isDuplicateKey(Throwable throwable) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (current.getClass().getSimpleName().contains("DuplicateKeyException")) {
                return true;
            }
            String message = current.getMessage();
            if (message != null) {
                String lower = message.toLowerCase();
                if (lower.contains("unique") || lower.contains("duplicate")) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 判断是否为 MyBatis-Plus 乐观锁更新失败。
     */
    public static boolean isOptimisticLockFailure(Throwable throwable) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            String className = current.getClass().getName();
            if (className.contains("MybatisPlusException")) {
                String message = current.getMessage();
                if (message != null && (message.contains("版本") || message.contains("更新失败"))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 更新路径必须携带 version；插入冲突转更新时可不传 version。
     */
    public static void requireVersionForUpdate(Integer version, boolean insertRecovery) {
        if (!insertRecovery && version == null) {
            throw conflict();
        }
    }

    /**
     * 校验领域对象携带的版本号与数据库当前版本一致。
     */
    public static void assertVersionMatch(Integer expectedVersion, Integer actualVersion) {
        if (expectedVersion != null && actualVersion != null && !expectedVersion.equals(actualVersion)) {
            throw conflict();
        }
    }

    /**
     * 乐观锁冲突时抛出业务异常，否则原样抛出。
     */
    public static void rethrowIfOptimisticLockFailure(Exception ex) {
        if (isOptimisticLockFailure(ex)) {
            throw conflict();
        }
    }

    /** 构造并发冲突业务异常（HTTP 409） */
    public static BizException conflict() {
        return new BizException(ErrorCode.CONFLICT.getCode(), ErrorCode.CONFLICT.getMessage());
    }
}
