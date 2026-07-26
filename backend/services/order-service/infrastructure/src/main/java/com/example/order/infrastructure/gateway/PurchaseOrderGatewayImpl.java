package com.example.order.infrastructure.gateway;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.common.core.persistence.VersionedPersistence;
import com.example.order.domain.gateway.PurchaseOrderGateway;
import com.example.order.domain.model.OrderStatus;
import com.example.order.domain.model.PurchaseOrder;
import com.example.order.infrastructure.mapper.PurchaseOrderMapper;
import com.example.order.infrastructure.po.PurchaseOrderPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 采购订单网关实现。
 * <p>
 * 新建订单直接插入；状态变更（支付/取消）通过 {@code @Version} 乐观锁更新，防止并发重复支付。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class PurchaseOrderGatewayImpl implements PurchaseOrderGateway {

    /** 采购订单 Mapper */
    private final PurchaseOrderMapper purchaseOrderMapper;

    /** {@inheritDoc} */
    @Override
    public void save(PurchaseOrder order) {
        PurchaseOrderPO po = toPO(order);
        purchaseOrderMapper.insert(po);
        order.assignId(po.getId());
        order.assignVersion(po.getVersion());
        if (po.getCreateTime() != null) {
            order.assignCreateTime(po.getCreateTime());
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * 更新时校验 version，0 行影响或 MP 乐观锁异常均视为并发冲突。
     * </p>
     */
    @Override
    public void update(PurchaseOrder order) {
        PurchaseOrderPO po = toPO(order);
        po.setId(order.getId());
        po.setVersion(order.getVersion());
        try {
            int rows = purchaseOrderMapper.updateById(po);
            if (rows == 0 && order.getVersion() != null) {
                throw VersionedPersistence.conflict();
            }
            order.assignVersion(po.getVersion());
        } catch (Exception ex) {
            VersionedPersistence.rethrowIfOptimisticLockFailure(ex);
            throw ex;
        }
    }

    /** {@inheritDoc} */
    @Override
    public Optional<PurchaseOrder> findById(Long orderId) {
        PurchaseOrderPO po = purchaseOrderMapper.selectById(orderId);
        if (po == null) {
            return Optional.empty();
        }
        return Optional.of(toDomain(po));
    }

    /** {@inheritDoc} */
    @Override
    public List<PurchaseOrder> findByUserId(Long userId) {
        return purchaseOrderMapper.selectList(
                        Wrappers.<PurchaseOrderPO>lambdaQuery()
                                .eq(PurchaseOrderPO::getUserId, userId)
                                .orderByDesc(PurchaseOrderPO::getCreateTime))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    /** {@inheritDoc} — 供超时取消定时任务批量拉取待付款订单 */
    @Override
    public List<PurchaseOrder> findPendingCreatedBefore(LocalDateTime deadline) {
        return purchaseOrderMapper.selectList(
                        Wrappers.<PurchaseOrderPO>lambdaQuery()
                                .eq(PurchaseOrderPO::getStatus, OrderStatus.PENDING.name())
                                .lt(PurchaseOrderPO::getCreateTime, deadline))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    /** 领域对象 → PO（不含 id/version，由调用方按场景设置） */
    private PurchaseOrderPO toPO(PurchaseOrder order) {
        PurchaseOrderPO po = new PurchaseOrderPO();
        po.setUserId(order.getUserId());
        po.setMerchantId(order.getMerchantId());
        po.setSkuId(order.getSkuId());
        po.setQuantity(order.getQuantity());
        po.setTotalAmount(order.getTotalAmount());
        po.setStatus(order.getStatus().name());
        return po;
    }

    /** PO → 领域对象，含乐观锁 version。 */
    private PurchaseOrder toDomain(PurchaseOrderPO po) {
        OrderStatus status = parseStatus(po.getStatus());
        return new PurchaseOrder(
                po.getId(),
                po.getUserId(),
                po.getMerchantId(),
                po.getSkuId(),
                po.getQuantity(),
                po.getTotalAmount(),
                status,
                po.getCreateTime(),
                po.getVersion());
    }

    /** 兼容历史状态值 CREATED，统一映射为 PENDING。 */
    private OrderStatus parseStatus(String status) {
        if (status == null) {
            return OrderStatus.PENDING;
        }
        if ("PAID".equals(status)) {
            return OrderStatus.PAID;
        }
        if ("CANCELLED".equals(status)) {
            return OrderStatus.CANCELLED;
        }
        return OrderStatus.PENDING;
    }
}
