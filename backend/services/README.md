# 业务模块（限界上下文）

每个 `*-service` 是一个限界上下文，内含 COLA 五层，**不单独启动**，由 `store-server` 聚合全部 `*-adapter` 以单 Spring Boot 运行。

| 模块 | BC | 职责 |
|------|-----|------|
| `account-service` | 账户 | 充值、扣款、商户入账、流水 |
| `inventory-service` | 库存 | 加库存、扣库存、流水 |
| `order-service` | 交易 | 下单编排 |
| `settlement-service` | 结算 | 日结对账、定时 Job |

## COLA 依赖方向

```text
adapter → client (ServiceI + Cmd/Qry)
       → app (ServiceImpl → CmdExe / QryExe)
       → infrastructure → domain
```

各 BC 统一采用 **COLA 标准分包**：
- `client/api/*ServiceI`：对外服务接口
- `client/dto/command/*Cmd`：写操作入参
- `client/dto/query/*Qry`：读操作入参
- `app/service/*ServiceImpl`：薄门面，委托 Exe
- `app/executor/*CmdExe`：写用例执行器
- `app/executor/query/*QryExe`：读用例执行器（可直接访问 Mapper）

## 跨 BC 协作

- **写操作**：Order BC 通过 `OrderPaySettlementEvent` 解耦 Account / Inventory 副作用
- **读操作**：跨 BC 通过 `*QueryServiceI` 接口查询（如 Settlement → OrderQueryServiceI）
- 同进程、同库，关键路径仍可在同一 `@Transactional` 内保证 ACID
