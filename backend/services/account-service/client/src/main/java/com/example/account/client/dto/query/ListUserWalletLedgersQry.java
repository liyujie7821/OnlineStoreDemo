package com.example.account.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 查询用户钱包流水 */
@Data
public class ListUserWalletLedgersQry {
    @NotNull
    private Long userId;
}
