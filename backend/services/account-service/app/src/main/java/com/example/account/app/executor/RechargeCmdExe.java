package com.example.account.app.executor;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.example.account.app.assembler.WalletAssembler;
import com.example.account.app.support.WalletLedgerSupport;
import com.example.account.client.dto.WalletResponse;
import com.example.account.client.dto.command.RechargeCmd;
import com.example.account.domain.gateway.IdempotencyGateway;
import com.example.account.domain.gateway.UserAccountGateway;
import com.example.account.domain.model.Money;
import com.example.account.domain.model.UserAccount;
import com.example.common.core.exception.BizException;
import com.example.common.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 用户充值命令执行器。
 */
@Component
@RequiredArgsConstructor
public class RechargeCmdExe {

    private static final String BIZ_TYPE_RECHARGE = "RECHARGE";

    private final UserAccountGateway userAccountGateway;
    private final IdempotencyGateway idempotencyGateway;
    private final WalletLedgerSupport walletLedgerSupport;
    private final WalletAssembler walletAssembler;

    /**
     * 用户充值，支持幂等键防重复提交。
     *
     * @param cmd 充值命令
     * @return 充值后钱包信息
     */
    @Transactional(rollbackFor = Exception.class)
    public WalletResponse execute(RechargeCmd cmd) {
        String idempotencyKey = cmd.getIdempotencyKey();
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return doRecharge(cmd);
        }

        var cachedResult = idempotencyGateway.findResult(idempotencyKey);
        if (cachedResult.isPresent()) {
            return parseIdempotentResponse(cachedResult.get(), cmd.getUserId(), cmd.getAmount());
        }

        try {
            idempotencyGateway.markPending(idempotencyKey, BIZ_TYPE_RECHARGE);
        } catch (DuplicateKeyException ex) {
            if (idempotencyGateway.isProcessing(idempotencyKey)) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "充值请求处理中，请稍后重试");
            }
            return parseIdempotentResponse(
                    idempotencyGateway.findResult(idempotencyKey)
                            .orElseThrow(() -> new BizException(ErrorCode.BAD_REQUEST.getCode(), "幂等记录异常")),
                    cmd.getUserId(),
                    cmd.getAmount());
        }

        WalletResponse response = doRecharge(cmd);
        idempotencyGateway.saveResult(idempotencyKey, buildIdempotentPayload(cmd.getUserId(), cmd.getAmount(), response));
        return response;
    }

    private WalletResponse doRecharge(RechargeCmd cmd) {
        UserAccount account = userAccountGateway.findByUserIdForUpdate(cmd.getUserId())
                .orElse(new UserAccount(cmd.getUserId(), Money.cny(BigDecimal.ZERO)));
        account.recharge(Money.cny(cmd.getAmount()));
        userAccountGateway.save(account);
        walletLedgerSupport.insertLedger(WalletLedgerSupport.OWNER_USER, cmd.getUserId(), "RECHARGE", cmd.getAmount(),
                account.getBalance().getAmount(), "CNY", null, "用户充值");
        return walletAssembler.toUserWalletResponse(cmd.getUserId(), account.getBalance().getAmount(), "CNY", false);
    }

    private WalletResponse parseIdempotentResponse(String payload, Long userId, BigDecimal amount) {
        JSONObject json = JSON.parseObject(payload);
        Long storedUserId = json.getLong("userId");
        BigDecimal storedAmount = json.getBigDecimal("amount");
        if (!userId.equals(storedUserId) || amount.compareTo(storedAmount) != 0) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "幂等键已被其他请求占用");
        }
        return json.getObject("response", WalletResponse.class);
    }

    private String buildIdempotentPayload(Long userId, BigDecimal amount, WalletResponse response) {
        JSONObject json = new JSONObject();
        json.put("userId", userId);
        json.put("amount", amount);
        json.put("response", response);
        return json.toJSONString();
    }
}
