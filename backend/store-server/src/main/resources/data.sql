-- 演示种子数据

INSERT INTO user_account (user_id, balance, currency)
SELECT 1, 1000.00, 'CNY' WHERE NOT EXISTS (SELECT 1 FROM user_account WHERE user_id = 1);

INSERT INTO merchant_account (merchant_id, balance, currency)
SELECT 1, 0.00, 'CNY' WHERE NOT EXISTS (SELECT 1 FROM merchant_account WHERE merchant_id = 1);

INSERT INTO sku (id, merchant_id, name, price, status)
SELECT 1, 1, 'Demo SKU', 99.00, 'ON_SALE' WHERE NOT EXISTS (SELECT 1 FROM sku WHERE id = 1);

INSERT INTO merchant_stock (merchant_id, sku_id, quantity)
SELECT 1, 1, 100 WHERE NOT EXISTS (SELECT 1 FROM merchant_stock WHERE merchant_id = 1 AND sku_id = 1);
