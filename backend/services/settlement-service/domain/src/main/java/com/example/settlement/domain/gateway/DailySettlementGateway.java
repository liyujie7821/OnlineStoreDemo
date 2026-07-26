package com.example.settlement.domain.gateway;

import com.example.settlement.domain.model.DailySettlement;

import java.time.LocalDate;
import java.util.Optional;

/**
 * 日结算领域网关接口。
 * <p>
 * 定义日结算聚合根的持久化与查询能力，由基础设施层实现（依赖倒置）。
 * </p>
 */
public interface DailySettlementGateway {

    /**
     * 保存日结算记录。
     *
     * @param settlement 日结算聚合根
     */
    void save(DailySettlement settlement);

    /**
     * 根据商户 ID 与结算日期查询日结算记录。
     *
     * @param merchantId 商户 ID
     * @param date       结算日期
     * @return 存在则返回结算记录，否则为空
     */
    Optional<DailySettlement> find(Long merchantId, LocalDate date);
}
