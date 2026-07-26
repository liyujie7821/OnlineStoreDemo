package com.example.account.client.dto.query;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 查询用户钱包 */
@Data
public class GetUserWalletQry {
    @NotNull
    private Long userId;
}
