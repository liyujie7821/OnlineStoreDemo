package com.example.account.app.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.account.client.dto.WalletLedgerResponse;
import com.example.account.infrastructure.mapper.WalletLedgerMapper;
import com.example.account.infrastructure.po.WalletLedgerPO;
import com.example.common.core.persistence.VersionedPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 钱包流水读写支持组件（供各 CmdExe 复用）。
 */
@Component
@RequiredArgsConstructor
public class WalletLedgerSupport {

    /** 流水归属：用户 */
    public static final String OWNER_USER = "USER";

    /** 流水归属：商家 */
    public static final String OWNER_MERCHANT = "MERCHANT";

    private final WalletLedgerMapper walletLedgerMapper;

    /** 查询指定账户流水（时间倒序） */
    public List<WalletLedgerResponse> listLedgers(String ownerType, Long ownerId) {
        return walletLedgerMapper.selectList(
                        Wrappers.<WalletLedgerPO>lambdaQuery()
                                .eq(WalletLedgerPO::getOwnerType, ownerType)
                                .eq(WalletLedgerPO::getOwnerId, ownerId)
                                .orderByDesc(WalletLedgerPO::getCreateTime))
                .stream()
                .map(this::toLedgerResponse)
                .toList();
    }

    /**
     * 插入流水；{@code bizRef} 非空时依赖唯一索引防重复。
     * <p>须在账户余额已持久化之后、同一事务内调用。</p>
     */
    public void insertLedger(String ownerType, Long ownerId, String changeType, BigDecimal amount,
                             BigDecimal balanceAfter, String currency, String bizRef, String remark) {
        WalletLedgerPO po = new WalletLedgerPO();
        po.setOwnerType(ownerType);
        po.setOwnerId(ownerId);
        po.setChangeType(changeType);
        po.setAmount(amount);
        po.setBalanceAfter(balanceAfter);
        po.setCurrency(currency);
        po.setBizRef(bizRef);
        po.setRemark(remark);
        try {
            walletLedgerMapper.insert(po);
        } catch (Exception ex) {
            if (bizRef != null && VersionedPersistence.isDuplicateKey(ex)) {
                return;
            }
            throw ex;
        }
    }

    /** {@code bizRef} 对应流水已存在时视为已处理（幂等） */
    public boolean isLedgerProcessed(String ownerType, Long ownerId, String bizRef) {
        if (bizRef == null || bizRef.isBlank()) {
            return false;
        }
        Long count = walletLedgerMapper.selectCount(
                Wrappers.<WalletLedgerPO>lambdaQuery()
                        .eq(WalletLedgerPO::getOwnerType, ownerType)
                        .eq(WalletLedgerPO::getOwnerId, ownerId)
                        .eq(WalletLedgerPO::getBizRef, bizRef));
        return count != null && count > 0;
    }

    private WalletLedgerResponse toLedgerResponse(WalletLedgerPO po) {
        return WalletLedgerResponse.builder()
                .ledgerId(po.getId())
                .ownerType(po.getOwnerType())
                .ownerId(po.getOwnerId())
                .changeType(po.getChangeType())
                .amount(po.getAmount())
                .balanceAfter(po.getBalanceAfter())
                .currency(po.getCurrency())
                .bizRef(po.getBizRef())
                .remark(po.getRemark())
                .createTime(po.getCreateTime())
                .build();
    }
}
