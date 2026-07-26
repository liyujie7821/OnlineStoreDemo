package com.example.inventory.app.executor;

import com.example.common.core.exception.BizException;
import com.example.inventory.app.support.SkuSupport;
import com.example.inventory.app.support.StockLedgerSupport;
import com.example.inventory.client.dto.command.DeductStockCmd;
import com.example.inventory.domain.gateway.MerchantStockGateway;
import com.example.inventory.domain.model.MerchantStock;
import com.example.inventory.infrastructure.po.SkuPO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** {@link DeductStockCmdExe} 单元测试 */
@ExtendWith(MockitoExtension.class)
class DeductStockCmdExeTest {

    @Mock
    private MerchantStockGateway merchantStockGateway;
    @Mock
    private SkuSupport skuSupport;
    @Mock
    private StockLedgerSupport stockLedgerSupport;

    @InjectMocks
    private DeductStockCmdExe deductStockCmdExe;

    @Test
    void execute_decreasesQuantity() {
        when(skuSupport.requireSku(10L, 1L)).thenReturn(new SkuPO());
        when(merchantStockGateway.find(1L, 10L))
                .thenReturn(java.util.Optional.of(new MerchantStock(1L, 10L, 10)));

        deductStockCmdExe.execute(DeductStockCmd.builder().merchantId(1L).skuId(10L).quantity(3).build());

        verify(merchantStockGateway).save(any(MerchantStock.class));
        verify(stockLedgerSupport).insertStockLedger(eq(1L), eq(10L), eq(-3), eq(7), eq("DEDUCT"), isNull());
    }

    @Test
    void execute_whenInsufficient_throws() {
        when(skuSupport.requireSku(10L, 1L)).thenReturn(new SkuPO());
        when(merchantStockGateway.find(1L, 10L))
                .thenReturn(java.util.Optional.of(new MerchantStock(1L, 10L, 1)));

        assertThrows(BizException.class, () -> deductStockCmdExe.execute(
                DeductStockCmd.builder().merchantId(1L).skuId(10L).quantity(5).build()));
        verify(merchantStockGateway, never()).save(any());
    }
}
