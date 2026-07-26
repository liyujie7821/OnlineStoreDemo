package com.example.common.core.persistence;

import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link VersionedRetry} 单元测试。
 * <p>覆盖乐观锁冲突重试、超限失败、非 CONFLICT 异常不重试等场景。</p>
 */
class VersionedRetryTest {

    /** 首次 CONFLICT、第二次成功时应返回结果且共尝试 2 次 */
    @Test
    void execute_retriesOnConflictThenSucceeds() {
        AtomicInteger attempts = new AtomicInteger();

        String result = VersionedRetry.execute(() -> {
            if (attempts.incrementAndGet() < 2) {
                throw VersionedPersistence.conflict();
            }
            return "ok";
        });

        assertEquals("ok", result);
        assertEquals(2, attempts.get());
    }

    /** 连续 CONFLICT 达到上限后应抛出 CONFLICT 异常 */
    @Test
    void execute_throwsAfterMaxAttempts() {
        AtomicInteger attempts = new AtomicInteger();

        BizException ex = assertThrows(BizException.class, () ->
                VersionedRetry.execute(3, () -> {
                    attempts.incrementAndGet();
                    throw VersionedPersistence.conflict();
                }));

        assertEquals(ErrorCode.CONFLICT.getCode(), ex.getCode());
        assertEquals(3, attempts.get());
    }

    /** BAD_REQUEST 等非 CONFLICT 异常不应触发重试 */
    @Test
    void execute_doesNotRetryOtherBizExceptions() {
        AtomicInteger attempts = new AtomicInteger();

        assertThrows(BizException.class, () -> VersionedRetry.execute(() -> {
            attempts.incrementAndGet();
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "bad");
        }));

        assertEquals(1, attempts.get());
    }
}
