package com.example.inventory.app.executor;

import com.example.inventory.app.assembler.StockAssembler;
import com.example.inventory.app.support.StockLedgerSupport;
import com.example.inventory.client.dto.ProductResponse;
import com.example.inventory.client.dto.command.CreateProductCmd;
import com.example.inventory.domain.gateway.MerchantStockGateway;
import com.example.inventory.domain.model.MerchantStock;
import com.example.inventory.infrastructure.mapper.SkuMapper;
import com.example.inventory.infrastructure.po.SkuPO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** {@link CreateProductCmdExe} 单元测试 */
@ExtendWith(MockitoExtension.class)
class CreateProductCmdExeTest {

    @Mock
    private MerchantStockGateway merchantStockGateway;
    @Mock
    private SkuMapper skuMapper;
    @Mock
    private StockLedgerSupport stockLedgerSupport;
    @Mock
    private StockAssembler stockAssembler;

    @InjectMocks
    private CreateProductCmdExe createProductCmdExe;

    @Test
    void execute_insertsSkuAndInitialStock() {
        CreateProductCmd cmd = new CreateProductCmd();
        cmd.setMerchantId(1L);
        cmd.setName("New SKU");
        cmd.setPrice(new BigDecimal("88.00"));
        cmd.setInitialQuantity(20);
        doAnswer(invocation -> {
            SkuPO inserted = invocation.getArgument(0);
            inserted.setId(10L);
            return 1;
        }).when(skuMapper).insert(any(SkuPO.class));
        when(stockAssembler.toProductResponse(any(SkuPO.class), org.mockito.ArgumentMatchers.eq(20)))
                .thenReturn(ProductResponse.builder().skuId(10L).quantity(20).build());

        ProductResponse response = createProductCmdExe.execute(cmd);

        assertEquals(10L, response.getSkuId());
        assertEquals(20, response.getQuantity());
        verify(merchantStockGateway).save(any(MerchantStock.class));
        verify(stockLedgerSupport).insertStockLedger(eq(1L), eq(10L), eq(20), eq(20), eq("LIST"), isNull());
    }
}
