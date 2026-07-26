package com.example.account.infrastructure.gateway;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.account.domain.gateway.IdempotencyGateway;
import com.example.account.infrastructure.mapper.IdempotencyRecordMapper;
import com.example.account.infrastructure.po.IdempotencyRecordPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 幂等记录仓储网关实现。
 * <p>
 * 通过 {@code idempotency_record} 表的唯一索引保证幂等键全局唯一。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class IdempotencyGatewayImpl implements IdempotencyGateway {

    /** 幂等记录 Mapper */
    private final IdempotencyRecordMapper idempotencyRecordMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<String> findResult(String idempotencyKey) {
        IdempotencyRecordPO po = selectByKey(idempotencyKey);
        if (po == null || po.getBizResult() == null) {
            return Optional.empty();
        }
        return Optional.of(po.getBizResult());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isProcessing(String idempotencyKey) {
        IdempotencyRecordPO po = selectByKey(idempotencyKey);
        return po != null && po.getBizResult() == null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markPending(String idempotencyKey, String bizType) {
        IdempotencyRecordPO po = new IdempotencyRecordPO();
        po.setIdempotencyKey(idempotencyKey);
        po.setBizType(bizType);
        idempotencyRecordMapper.insert(po);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void saveResult(String idempotencyKey, String bizResult) {
        idempotencyRecordMapper.update(null, Wrappers.<IdempotencyRecordPO>lambdaUpdate()
                .eq(IdempotencyRecordPO::getIdempotencyKey, idempotencyKey)
                .set(IdempotencyRecordPO::getBizResult, bizResult));
    }

    /**
     * 按幂等键查询记录。
     *
     * @param idempotencyKey 幂等键
     * @return 持久化对象；不存在时返回 {@code null}
     */
    private IdempotencyRecordPO selectByKey(String idempotencyKey) {
        return idempotencyRecordMapper.selectOne(
                Wrappers.<IdempotencyRecordPO>lambdaQuery()
                        .eq(IdempotencyRecordPO::getIdempotencyKey, idempotencyKey));
    }
}
