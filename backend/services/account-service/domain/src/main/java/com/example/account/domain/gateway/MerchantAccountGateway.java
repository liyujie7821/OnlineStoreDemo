package com.example.account.domain.gateway;

import com.example.account.domain.model.MerchantAccount;

import java.util.List;
import java.util.Optional;

/**
 * 商家账户仓储网关接口。
 */
public interface MerchantAccountGateway {

    /**
     * 根据商家 ID 查询账户（无锁，仅供读场景）。
     */
    Optional<MerchantAccount> findByMerchantId(Long merchantId);

    /**
     * 根据商家 ID 查询账户并加行级悲观锁（须在事务内调用，供余额变更使用）。
     */
    Optional<MerchantAccount> findByMerchantIdForUpdate(Long merchantId);

    /**
     * 保存账户余额：先 {@code SELECT FOR UPDATE}，不存在则插入，存在则更新。
     */
    void save(MerchantAccount account);

    /** 查询全部已有账户的商户 ID 列表。 */
    List<Long> listAllMerchantIds();
}
