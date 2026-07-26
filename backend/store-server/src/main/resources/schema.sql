-- H2 schema for store-server (all bounded contexts)

CREATE TABLE IF NOT EXISTS user_account (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT         NOT NULL,
    balance     DECIMAL(18, 2) NOT NULL DEFAULT 0,
    currency    VARCHAR(8)     NOT NULL DEFAULT 'CNY',
    create_time TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_user_account_user ON user_account(user_id);

CREATE TABLE IF NOT EXISTS merchant_account (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT         NOT NULL,
    balance     DECIMAL(18, 2) NOT NULL DEFAULT 0,
    currency    VARCHAR(8)     NOT NULL DEFAULT 'CNY',
    create_time TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_merchant_account_merchant ON merchant_account(merchant_id);

CREATE TABLE IF NOT EXISTS sku (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT         NOT NULL,
    name        VARCHAR(128)   NOT NULL,
    price       DECIMAL(18, 2) NOT NULL,
    status      VARCHAR(16)    NOT NULL DEFAULT 'ON_SALE'
);

CREATE TABLE IF NOT EXISTS merchant_stock (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    sku_id      BIGINT NOT NULL,
    quantity    INT    NOT NULL DEFAULT 0,
    version     INT    NOT NULL DEFAULT 0,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_merchant_stock ON merchant_stock(merchant_id, sku_id);

CREATE TABLE IF NOT EXISTS purchase_order (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT         NOT NULL,
    merchant_id  BIGINT         NOT NULL,
    sku_id       BIGINT         NOT NULL,
    quantity     INT            NOT NULL,
    total_amount DECIMAL(18, 2) NOT NULL,
    status       VARCHAR(16)    NOT NULL,
    version      INT            NOT NULL DEFAULT 0,
    create_time  TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS daily_settlement (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id      BIGINT         NOT NULL,
    settlement_date  DATE           NOT NULL,
    sold_amount      DECIMAL(18, 2) NOT NULL DEFAULT 0,
    account_balance  DECIMAL(18, 2) NOT NULL DEFAULT 0,
    matched          BOOLEAN        NOT NULL DEFAULT FALSE,
    status           VARCHAR(16)    NOT NULL,
    version          INT            NOT NULL DEFAULT 0,
    create_time      TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_daily_settlement ON daily_settlement(merchant_id, settlement_date);

CREATE TABLE IF NOT EXISTS wallet_ledger (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_type    VARCHAR(16)    NOT NULL,
    owner_id      BIGINT         NOT NULL,
    change_type   VARCHAR(32)    NOT NULL,
    amount        DECIMAL(18, 2) NOT NULL,
    balance_after DECIMAL(18, 2) NOT NULL,
    currency      VARCHAR(8)     NOT NULL DEFAULT 'CNY',
    biz_ref       VARCHAR(64),
    remark        VARCHAR(255),
    create_time   TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_wallet_ledger_owner ON wallet_ledger(owner_type, owner_id);
CREATE UNIQUE INDEX IF NOT EXISTS uk_wallet_ledger_biz ON wallet_ledger(owner_type, owner_id, biz_ref);

CREATE TABLE IF NOT EXISTS stock_ledger (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id    BIGINT      NOT NULL,
    sku_id         BIGINT      NOT NULL,
    delta          INT         NOT NULL,
    quantity_after INT         NOT NULL,
    reason         VARCHAR(32) NOT NULL,
    biz_ref        VARCHAR(64),
    create_time    TIMESTAMP   DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_stock_ledger_merchant ON stock_ledger(merchant_id, sku_id);
CREATE UNIQUE INDEX IF NOT EXISTS uk_stock_ledger_biz ON stock_ledger(merchant_id, sku_id, biz_ref);

CREATE TABLE IF NOT EXISTS idempotency_record (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    idempotency_key VARCHAR(128) NOT NULL,
    biz_type        VARCHAR(32)  NOT NULL,
    biz_result      VARCHAR(512),
    create_time     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_idempotency_key ON idempotency_record(idempotency_key);
