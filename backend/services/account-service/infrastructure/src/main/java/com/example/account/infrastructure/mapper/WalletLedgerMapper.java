package com.example.account.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.account.infrastructure.po.WalletLedgerPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 钱包流水 MyBatis-Plus Mapper。
 * <p>
 * 提供 {@code wallet_ledger} 表的基础 CRUD 操作。
 * </p>
 */
@Mapper
public interface WalletLedgerMapper extends BaseMapper<WalletLedgerPO> {
}
