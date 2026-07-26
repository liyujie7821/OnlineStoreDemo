package com.example.account.infrastructure.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 幂等记录持久化对象。
 * <p>
 * 对应数据库表 {@code idempotency_record}，用于持久化 API 幂等键及处理结果，
 * 与业务事务一并提交，避免依赖易失性缓存。
 * </p>
 */
@Data
@TableName("idempotency_record")
public class IdempotencyRecordPO {

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 客户端传入的幂等键（全局唯一） */
    private String idempotencyKey;

    /** 业务类型，如 RECHARGE */
    private String bizType;

    /**
     * 幂等结果 JSON。
     * <p>
     * 处理完成前为 {@code null}，完成后写入包含请求摘要与响应体的 JSON。
     * </p>
     */
    private String bizResult;

    /** 创建时间 */
    private LocalDateTime createTime;
}
