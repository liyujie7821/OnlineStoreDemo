# 线上商城 Demo — 商品交易系统

模块化单体（Modular Monolith）：**一个 Spring Boot 进程**，按 DDD 限界上下文拆分业务模块，本地 H2 零依赖启动。

## 架构说明

### 理想架构（生产级参考）

面向高并发、多团队独立部署时，常见选型为：

| 层次 | 典型方案 |
|------|----------|
| 部署 | 按 BC 拆微服务（Account / Inventory / Order / Settlement） |
| 网关 | Spring Cloud Gateway |
| 注册/配置 | Nacos |
| 数据库 | 各 BC 独立 MySQL |
| 跨 BC 一致性 | Saga / TCC / 可靠消息 |
| 缓存/锁/消息 | Redis、RocketMQ |

### 本项目实际设计

核心约束：**本地零中间件，一个 Spring Boot 即可跑通完整交易链路。**

| 理想方案 | 本项目 | 原因 |
|----------|--------|------|
| 多微服务 | 单 `store-server` | 只启动 1 个进程 |
| 多数据库 | 单 H2 | 无需安装 MySQL |
| 分布式锁 | JVM 锁 | 单进程足够 |
| Feign 跨服务 | 同进程 AppService 直调 | 同一 `@Transactional` 可 ACID |
| TCC/Saga | 本地事务 | 单库强一致 |

**仍保留 DDD 模块拆分**：部署是一个服务，代码按限界上下文分模块，领域边界与依赖方向清晰。

```text
OnlineStoreDemo/
├── scripts/
│   ├── start.sh                      # ★ 一键启动（后端 + 前端）
│   └── stop.sh                       # 停止全部服务
├── frontend/                         # Vue 3 前端（可选）
└── backend/
    ├── store-server/                 # ★ 唯一启动入口
    ├── shared/common-core/           # Result、异常、JvmLock
    └── services/                     # 按 BC 拆分（COLA 分层）
        ├── account-service/          # 账户：充值、扣款、商户入账
        ├── inventory-service/        # 库存：加库存、扣库存
        ├── order-service/            # 交易：下单编排
        └── settlement-service/       # 结算：日结对账
```

### 限界上下文

| BC | 聚合根 | 能力 |
|----|--------|------|
| Account | `UserAccount`, `MerchantAccount` | 充值（DB 幂等）、扣款、商户入账 |
| Inventory | `MerchantStock` | 加库存、扣库存 |
| Order | `PurchaseOrder` | 下单编排（本地事务） |
| Settlement | `DailySettlement` | 日结 Job |

### COLA 分层（每个 BC 内）

```text
adapter（REST） → app（用例编排） → infrastructure → domain ← client（DTO）
```

跨 BC 调用：`order-app` 直接注入 `WalletAppService`、`StockAppService`（同进程方法调用）。

## 快速启动

### 一键启动（推荐）

在项目根目录执行：

```bash
./scripts/start.sh
```

脚本会自动完成：

1. 若检测到前后端已在运行 → **先停止旧进程**
2. `mvn package` 编译后端并启动 `store-server`（默认端口 **8080**）
3. 启动前端 Vite 开发服务器（默认端口 **5173**）
4. 轮询健康检查，就绪后打印访问地址

停止服务：

```bash
./scripts/stop.sh
```

**环境要求**：JDK 17、Maven、Node.js（首次启动会自动 `npm install`）。macOS 下脚本会自动解析 `JAVA_HOME`；其他系统请自行 export。

**常用环境变量**（可选）：

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `BACKEND_PORT` | `8080` | 后端端口 |
| `FRONTEND_PORT` | `5173` | 前端端口 |
| `JAVA_HOME` | macOS 自动检测 | JDK 17 路径 |
| `MAX_WAIT_SECONDS` | `120` | 后端健康检查最长等待秒数 |

**日志与进程文件**：

| 路径 | 说明 |
|------|------|
| `.run/logs/backend.log` | 后端日志 |
| `.run/logs/frontend.log` | 前端日志 |
| `.run/pids/backend.pid` | 后端进程 PID |
| `.run/pids/frontend.pid` | 前端进程 PID |

正常冷启动约 **10 秒内**完成（含 Maven 编译 ~3s + Spring Boot ~3s + Vite ~1s）。

| 地址 | 说明 |
|------|------|
| http://127.0.0.1:5173 | 前端（用户/商家/日结页面） |
| http://127.0.0.1:8080/swagger-ui.html | API 文档 |
| http://127.0.0.1:8080/api/health | 健康检查 |
| http://127.0.0.1:8080/h2-console | H2 控制台（JDBC: `jdbc:h2:mem:store`, 用户 `sa`） |

### 手动启动（开发调试）

```bash
# 仅后端
cd backend
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn -pl store-server spring-boot:run

# 仅前端
cd frontend
npm install
npm run dev
```

## Demo 测试身份

本项目 **无登录、无用户名密码**，接口通过路径或请求体中的 **数字 ID** 标识用户/商家。直接调 API 与 Web 页面使用同一套种子数据：

| 用途 | ID | 说明 |
|------|-----|------|
| 用户 | `userId = 1` | 路径如 `/api/users/1/wallet`；初始余额 **1000.00 CNY** |
| 商家 | `merchantId = 1` | 路径如 `/api/merchants/1/wallet`；初始余额 **0.00 CNY** |
| 商品 | `skuId = 1` | 名称 Demo SKU，单价 **99.00 CNY**，商家 1 库存 **100 件** |

Web 前端在 `frontend/src/constants/demo.ts` 中写死上述 ID（`DEMO_USER_ID = 1`、`DEMO_MERCHANT_ID = 1`），未做账号切换。

## 业务流程验证

```bash
# 1. 查用户钱包
curl http://localhost:8080/api/users/1/wallet

# 2. 充值（Idempotency-Key 每次请求应唯一）
curl -X POST http://localhost:8080/api/users/1/wallet/recharges \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: recharge-001" \
  -d '{"amount": 100, "currency": "CNY"}'

# 3. 查询在售商品
curl http://localhost:8080/api/products

# 4. 创建待付款订单（不扣款）
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "merchantId": 1, "skuId": 1, "quantity": 2}'

# 5. 支付订单（将上一步返回的 orderId 代入）
curl -X POST http://localhost:8080/api/orders/1/pay \
  -H "Content-Type: application/json" \
  -d '{"userId": 1}'

# 6. 查询用户订单列表
curl http://localhost:8080/api/users/1/orders

# 7. 商家加库存（可选，种子数据已有 100 件）
curl -X POST http://localhost:8080/api/merchants/1/stocks \
  -H "Content-Type: application/json" \
  -d '{"skuId": 1, "quantity": 50}'

# 8. 日结
curl -X POST "http://localhost:8080/api/merchants/1/settlements/run?date=2026-07-25"
```

## 种子数据

| 实体 | ID | 初始值 |
|------|-----|--------|
| 用户 | 1 | 余额 1000.00 CNY |
| 商家 | 1 | 余额 0.00 CNY |
| SKU | 1 | Demo SKU，99.00 元，库存 100 件 |

数据来源：`backend/store-server/src/main/resources/data.sql`

## 技术栈

Spring Boot 3.2 · MyBatis-Plus · H2 · SpringDoc · JDK 17

## 前端

一键启动见上文 `./scripts/start.sh`；单独启动前端：

```bash
cd frontend
npm install
npm run dev
```

页面说明：

| 路由 | 功能 |
|------|------|
| `/` | 概览、后端连通性、操作流程指引 |
| `/user` | 用户 1：查余额、充值、下单、付款（固定 `userId=1`） |
| `/merchant` | 商家 1：商户余额、商品、补货、日结（固定 `merchantId=1`） |

开发模式下 Vite 将 `/api` 代理到 `http://localhost:8080`。

## 构建

```bash
cd backend && mvn clean package -DskipTests
```
