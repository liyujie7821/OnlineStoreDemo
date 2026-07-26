package com.example.common.core.lock;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * JVM 进程内可重入锁，用于单体部署下的并发控制（如防 SKU 超卖）。
 */
@Component
public class JvmLock {

    /** 锁键 → 可重入锁实例 */
    private final ConcurrentHashMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    /**
     * 在持有锁的情况下执行业务动作。
     *
     * @param key    锁键
     * @param waitMs 最大等待毫秒数
     * @param action 持锁期间执行的动作
     * @return 动作返回值
     */
    public <T> T executeWithLock(String key, long waitMs, LockedAction<T> action) {
        ReentrantLock lock = locks.computeIfAbsent(key, k -> new ReentrantLock());
        boolean acquired = false;
        try {
            acquired = lock.tryLock(waitMs, TimeUnit.MILLISECONDS);
            if (!acquired) {
                throw new IllegalStateException("Failed to acquire lock: " + key);
            }
            return action.execute();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Lock interrupted: " + key, e);
        } finally {
            if (acquired) {
                lock.unlock();
            }
        }
    }

    /**
     * 持锁期间执行的业务动作。
     *
     * @param <T> 返回值类型
     */
    @FunctionalInterface
    public interface LockedAction<T> {
        T execute();
    }
}
