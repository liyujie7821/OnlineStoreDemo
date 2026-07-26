package com.example.account.infrastructure.gateway;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.account.domain.gateway.UserAccountGateway;
import com.example.account.domain.model.Money;
import com.example.account.domain.model.UserAccount;
import com.example.account.infrastructure.mapper.UserAccountMapper;
import com.example.account.infrastructure.po.UserAccountPO;
import com.example.common.core.persistence.VersionedPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 用户账户仓储网关实现。
 * <p>
 * 余额变更使用 {@code SELECT FOR UPDATE} 悲观锁，插入冲突时依赖唯一索引转更新。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class UserAccountGatewayImpl implements UserAccountGateway {

    /** 用户账户数据访问 Mapper */
    private final UserAccountMapper userAccountMapper;

    /** {@inheritDoc} */
    @Override
    public Optional<UserAccount> findByUserId(Long userId) {
        UserAccountPO po = userAccountMapper.selectOne(
                Wrappers.<UserAccountPO>lambdaQuery().eq(UserAccountPO::getUserId, userId));
        if (po == null) {
            return Optional.empty();
        }
        return Optional.of(toDomain(po));
    }

    /** {@inheritDoc} */
    @Override
    public Optional<UserAccount> findByUserIdForUpdate(Long userId) {
        UserAccountPO po = userAccountMapper.selectByUserIdForUpdate(userId);
        if (po == null) {
            return Optional.empty();
        }
        return Optional.of(toDomain(po));
    }

    /** {@inheritDoc} */
    @Override
    public void save(UserAccount account) {
        UserAccountPO locked = userAccountMapper.selectByUserIdForUpdate(account.getUserId());
        if (locked == null) {
            insertAccount(account);
            return;
        }
        applyBalance(locked, account);
        userAccountMapper.updateById(locked);
    }

    /**
     * 首次插入；并发重复插入时捕获唯一键冲突，加锁后转更新。
     */
    private void insertAccount(UserAccount account) {
        UserAccountPO po = new UserAccountPO();
        po.setUserId(account.getUserId());
        po.setBalance(account.getBalance().getAmount());
        po.setCurrency(account.getBalance().getCurrency());
        try {
            userAccountMapper.insert(po);
        } catch (Exception ex) {
            if (!VersionedPersistence.isDuplicateKey(ex)) {
                throw ex;
            }
            UserAccountPO locked = userAccountMapper.selectByUserIdForUpdate(account.getUserId());
            if (locked == null) {
                throw ex;
            }
            applyBalance(locked, account);
            userAccountMapper.updateById(locked);
        }
    }

    /** 将领域对象余额写入 PO。 */
    private void applyBalance(UserAccountPO po, UserAccount account) {
        po.setBalance(account.getBalance().getAmount());
        po.setCurrency(account.getBalance().getCurrency());
    }

    /** PO → 领域对象。 */
    private UserAccount toDomain(UserAccountPO po) {
        return new UserAccount(po.getUserId(), Money.cny(po.getBalance()));
    }
}
