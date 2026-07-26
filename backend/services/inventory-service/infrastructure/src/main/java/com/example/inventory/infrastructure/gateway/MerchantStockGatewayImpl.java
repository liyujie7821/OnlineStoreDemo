package com.example.inventory.infrastructure.gateway;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.common.core.persistence.VersionedPersistence;
import com.example.inventory.domain.gateway.MerchantStockGateway;
import com.example.inventory.domain.model.MerchantStock;
import com.example.inventory.infrastructure.mapper.MerchantStockMapper;
import com.example.inventory.infrastructure.po.MerchantStockPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 商家库存仓储网关实现。
 * <p>
 * 负责商家库存聚合根与 {@link MerchantStockPO} 之间的转换及持久化。
 * 更新时使用 MyBatis-Plus {@code @Version} 乐观锁；并发插入时依赖唯一索引转更新。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class MerchantStockGatewayImpl implements MerchantStockGateway {

    /** 商家库存数据访问 Mapper */
    private final MerchantStockMapper merchantStockMapper;

    /** {@inheritDoc} */
    @Override
    public Optional<MerchantStock> find(Long merchantId, Long skuId) {
        MerchantStockPO po = merchantStockMapper.selectOne(
                Wrappers.<MerchantStockPO>lambdaQuery()
                        .eq(MerchantStockPO::getMerchantId, merchantId)
                        .eq(MerchantStockPO::getSkuId, skuId));
        if (po == null) {
            return Optional.empty();
        }
        return Optional.of(toDomain(po));
    }

    /** {@inheritDoc} */
    @Override
    public void save(MerchantStock stock) {
        MerchantStockPO existing = merchantStockMapper.selectOne(
                Wrappers.<MerchantStockPO>lambdaQuery()
                        .eq(MerchantStockPO::getMerchantId, stock.getMerchantId())
                        .eq(MerchantStockPO::getSkuId, stock.getSkuId()));
        if (existing == null) {
            insertStock(stock);
            return;
        }
        updateStock(existing, stock, false);
    }

    /**
     * 首次插入库存记录；并发重复插入时捕获唯一键冲突并转更新。
     */
    private void insertStock(MerchantStock stock) {
        MerchantStockPO po = new MerchantStockPO();
        po.setMerchantId(stock.getMerchantId());
        po.setSkuId(stock.getSkuId());
        po.setQuantity(stock.getQuantity());
        try {
            merchantStockMapper.insert(po);
        } catch (Exception ex) {
            if (!VersionedPersistence.isDuplicateKey(ex)) {
                throw ex;
            }
            MerchantStockPO existing = merchantStockMapper.selectOne(
                    Wrappers.<MerchantStockPO>lambdaQuery()
                            .eq(MerchantStockPO::getMerchantId, stock.getMerchantId())
                            .eq(MerchantStockPO::getSkuId, stock.getSkuId()));
            if (existing == null) {
                throw ex;
            }
            updateStock(existing, stock, true);
        }
    }

    /**
     * 按乐观锁版本更新库存数量。
     *
     * @param insertRecovery 是否为「插入冲突转更新」；为 true 时允许领域对象 version 为空
     */
    private void updateStock(MerchantStockPO existing, MerchantStock stock, boolean insertRecovery) {
        VersionedPersistence.requireVersionForUpdate(stock.getVersion(), insertRecovery);
        Integer expectedVersion = stock.getVersion() != null ? stock.getVersion() : existing.getVersion();
        VersionedPersistence.assertVersionMatch(expectedVersion, existing.getVersion());
        existing.setQuantity(stock.getQuantity());
        try {
            merchantStockMapper.updateById(existing);
        } catch (Exception ex) {
            VersionedPersistence.rethrowIfOptimisticLockFailure(ex);
            throw ex;
        }
    }

    /** PO → 领域对象，携带乐观锁 version。 */
    private MerchantStock toDomain(MerchantStockPO po) {
        return new MerchantStock(po.getMerchantId(), po.getSkuId(), po.getQuantity(), po.getVersion());
    }
}
