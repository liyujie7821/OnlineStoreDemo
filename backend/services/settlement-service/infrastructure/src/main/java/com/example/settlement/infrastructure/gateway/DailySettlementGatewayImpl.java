package com.example.settlement.infrastructure.gateway;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.common.core.persistence.VersionedPersistence;
import com.example.settlement.domain.gateway.DailySettlementGateway;
import com.example.settlement.domain.model.DailySettlement;
import com.example.settlement.infrastructure.mapper.DailySettlementMapper;
import com.example.settlement.infrastructure.po.DailySettlementPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

/**
 * 日结算网关实现。
 * <p>
 * 同一商户同一结算日仅允许一条记录，依赖唯一索引实现插入幂等。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class DailySettlementGatewayImpl implements DailySettlementGateway {

    /** MyBatis-Plus 日结算 Mapper */
    private final DailySettlementMapper dailySettlementMapper;

    /**
     * {@inheritDoc}
     * <p>
     * 并发重复执行日结时，捕获唯一键冲突并回填已有记录 ID，保证幂等。
     * </p>
     */
    @Override
    public void save(DailySettlement settlement) {
        DailySettlementPO po = new DailySettlementPO();
        po.setMerchantId(settlement.getMerchantId());
        po.setSettlementDate(settlement.getSettlementDate());
        po.setSoldAmount(settlement.getSoldAmount());
        po.setAccountBalance(settlement.getAccountBalance());
        po.setMatched(settlement.isMatched());
        po.setStatus(settlement.getStatus().name());
        if (settlement.getId() != null) {
            po.setId(settlement.getId());
            dailySettlementMapper.updateById(po);
            return;
        }
        try {
            dailySettlementMapper.insert(po);
            settlement.assignId(po.getId());
        } catch (Exception ex) {
            if (!VersionedPersistence.isDuplicateKey(ex)) {
                throw ex;
            }
            DailySettlementPO existing = dailySettlementMapper.selectOne(
                    Wrappers.<DailySettlementPO>lambdaQuery()
                            .eq(DailySettlementPO::getMerchantId, settlement.getMerchantId())
                            .eq(DailySettlementPO::getSettlementDate, settlement.getSettlementDate()));
            if (existing == null) {
                throw ex;
            }
            po.setId(existing.getId());
            dailySettlementMapper.updateById(po);
            settlement.assignId(existing.getId());
        }
    }

    /** {@inheritDoc} */
    @Override
    public Optional<DailySettlement> find(Long merchantId, LocalDate date) {
        DailySettlementPO po = dailySettlementMapper.selectOne(
                Wrappers.<DailySettlementPO>lambdaQuery()
                        .eq(DailySettlementPO::getMerchantId, merchantId)
                        .eq(DailySettlementPO::getSettlementDate, date));
        if (po == null) {
            return Optional.empty();
        }
        DailySettlement settlement = new DailySettlement(merchantId, date);
        settlement.assignId(po.getId());
        settlement.restore(
                po.getSoldAmount(),
                po.getAccountBalance(),
                Boolean.TRUE.equals(po.getMatched()),
                DailySettlement.SettlementStatus.valueOf(po.getStatus()));
        return Optional.of(settlement);
    }
}
