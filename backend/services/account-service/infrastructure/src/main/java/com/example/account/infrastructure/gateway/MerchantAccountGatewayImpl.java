package com.example.account.infrastructure.gateway;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.account.domain.gateway.MerchantAccountGateway;
import com.example.account.domain.model.MerchantAccount;
import com.example.account.domain.model.Money;
import com.example.account.infrastructure.mapper.MerchantAccountMapper;
import com.example.account.infrastructure.po.MerchantAccountPO;
import com.example.common.core.persistence.VersionedPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 商家账户仓储网关实现。
 * <p>
 * 余额变更使用 {@code SELECT FOR UPDATE} 悲观锁，插入冲突时依赖唯一索引转更新。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class MerchantAccountGatewayImpl implements MerchantAccountGateway {

    /** 商家账户数据访问 Mapper */
    private final MerchantAccountMapper merchantAccountMapper;

    /** {@inheritDoc} */
    @Override
    public Optional<MerchantAccount> findByMerchantId(Long merchantId) {
        MerchantAccountPO po = merchantAccountMapper.selectOne(
                Wrappers.<MerchantAccountPO>lambdaQuery().eq(MerchantAccountPO::getMerchantId, merchantId));
        if (po == null) {
            return Optional.empty();
        }
        return Optional.of(toDomain(po));
    }

    /** {@inheritDoc} */
    @Override
    public Optional<MerchantAccount> findByMerchantIdForUpdate(Long merchantId) {
        MerchantAccountPO po = merchantAccountMapper.selectByMerchantIdForUpdate(merchantId);
        if (po == null) {
            return Optional.empty();
        }
        return Optional.of(toDomain(po));
    }

    /** {@inheritDoc} */
    @Override
    public void save(MerchantAccount account) {
        MerchantAccountPO locked = merchantAccountMapper.selectByMerchantIdForUpdate(account.getMerchantId());
        if (locked == null) {
            insertAccount(account);
            return;
        }
        applyBalance(locked, account);
        merchantAccountMapper.updateById(locked);
    }

    /** 查询全部已有商家账户的商户 ID，供日结任务遍历。 */
    @Override
    public List<Long> listAllMerchantIds() {
        return merchantAccountMapper.selectList(Wrappers.lambdaQuery()).stream()
                .map(MerchantAccountPO::getMerchantId)
                .distinct()
                .toList();
    }

    /**
     * 首次插入；并发重复插入时捕获唯一键冲突，加锁后转更新。
     */
    private void insertAccount(MerchantAccount account) {
        MerchantAccountPO po = new MerchantAccountPO();
        po.setMerchantId(account.getMerchantId());
        po.setBalance(account.getBalance().getAmount());
        po.setCurrency(account.getBalance().getCurrency());
        try {
            merchantAccountMapper.insert(po);
        } catch (Exception ex) {
            if (!VersionedPersistence.isDuplicateKey(ex)) {
                throw ex;
            }
            MerchantAccountPO locked = merchantAccountMapper.selectByMerchantIdForUpdate(account.getMerchantId());
            if (locked == null) {
                throw ex;
            }
            applyBalance(locked, account);
            merchantAccountMapper.updateById(locked);
        }
    }

    /** 将领域对象余额写入 PO。 */
    private void applyBalance(MerchantAccountPO po, MerchantAccount account) {
        po.setBalance(account.getBalance().getAmount());
        po.setCurrency(account.getBalance().getCurrency());
    }

    /** PO → 领域对象。 */
    private MerchantAccount toDomain(MerchantAccountPO po) {
        return new MerchantAccount(po.getMerchantId(), Money.cny(po.getBalance()));
    }
}
