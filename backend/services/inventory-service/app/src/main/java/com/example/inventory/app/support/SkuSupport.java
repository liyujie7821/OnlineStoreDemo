package com.example.inventory.app.support;

import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import com.example.inventory.domain.gateway.MerchantStockGateway;
import com.example.inventory.domain.model.MerchantStock;
import com.example.inventory.infrastructure.mapper.SkuMapper;
import com.example.inventory.infrastructure.po.SkuPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** SKU 校验与查询支持 */
@Component
@RequiredArgsConstructor
public class SkuSupport {

    private final SkuMapper skuMapper;
    private final MerchantStockGateway merchantStockGateway;

    public SkuPO requireSku(Long skuId, Long merchantId) {
        SkuPO sku = skuMapper.selectById(skuId);
        if (sku == null || !merchantId.equals(sku.getMerchantId())) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "SKU 不存在");
        }
        return sku;
    }

    public int resolveQuantity(Long merchantId, Long skuId) {
        return merchantStockGateway.find(merchantId, skuId)
                .map(MerchantStock::getQuantity)
                .orElse(0);
    }
}
