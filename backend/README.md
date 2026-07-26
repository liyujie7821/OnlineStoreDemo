# 后端 — 模块化单体

## 启动

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn -pl store-server spring-boot:run
```

主类：`com.example.store.StoreApplication` · 端口 **8080** · 数据库 **H2 内存**

## Demo 测试身份

无登录鉴权，接口直接使用种子 ID：**用户 `1`、商家 `1`、SKU `1`**（详见根目录 [README](../README.md#demo-测试身份)）。示例：

```bash
curl http://localhost:8080/api/users/1/wallet
curl http://localhost:8080/swagger-ui.html
```

## 模块结构

| 路径 | 说明 |
|------|------|
| `store-server` | 唯一 Spring Boot 启动模块（配置、schema.sql、健康检查） |
| `shared/common-core` | 统一响应、异常、JvmLock |
| `services/account-service` | BC：账户（client / domain / infrastructure / app / adapter） |
| `services/inventory-service` | BC：库存 |
| `services/order-service` | BC：交易 |
| `services/settlement-service` | BC：结算 |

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
- `app/executor/query/*QryExe`：读用例执行器

`common-core` 可被各层引用，domain 不依赖其他 BC。

## 跨 BC 协作

同进程内，各 BC 均采用 **COLA CmdExe / QryExe** 标准分包，跨 BC 通过进程内同步领域事件协作：

```text
Adapter → *ServiceI (Client API)
       → *ServiceImpl (薄门面)
       → *CmdExe / *QryExe

PayOrderCmdExe
  → PaymentOrchestrator 发布 OrderPaySettlementEvent
  → WalletOrderPaySettlementHandler / StockOrderPaySettlementHandler
```

跨 BC 读操作通过 `*QueryServiceI` 接口查询（如 Settlement → OrderQueryServiceI、WalletQueryServiceI）。

## 构建与测试

```bash
mvn clean package -DskipTests
mvn test
```
