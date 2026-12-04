USE bookstore;

-- =============================================================================
-- 端到端快速路径（TC-DB-03 简化版）
-- 前置：已执行 04_procedures.sql、04_procedures_trading.sql、05_*、06_seed.sql
-- 样例书 9787302554321 种子库存为 0；下单会产生/累加 OPEN 缺书，发货前必须补库存。
-- =============================================================================

SET @cust := (SELECT customer_id FROM customer WHERE login_id = 'cust01' LIMIT 1);
SET @book := (SELECT book_id FROM book WHERE isbn = '9787302554321' LIMIT 1);
SET @staff := (SELECT staff_id FROM staff WHERE login_id = 'admin' LIMIT 1);

SELECT @cust AS customer_id, @book AS book_id, stock_qty
FROM inventory WHERE book_id = @book;

-- 1) 下单 2 册（库存不足时走 sp_register_shortage 累加缺书）
SET @oid := NULL;
CALL sp_place_order(
  @cust, '武汉市洪山区珞喻路1037号', '测试顾客甲', '13800000001',
  JSON_ARRAY(JSON_OBJECT('book_id', @book, 'quantity', 2)),
  @oid);

SELECT @oid AS new_order_id, order_no, payable_amount, payment_status, status
FROM orders WHERE order_id = @oid;

SELECT shortage_id, book_id, quantity, status, note
FROM shortage_request WHERE book_id = @book AND status IN ('OPEN', 'ORDERED')
ORDER BY shortage_id DESC LIMIT 3;

-- 2) 补库存（课堂演示可用 sp_add_stock；完整采购链路见 12_e2e_purchase_chain.sql）
CALL sp_add_stock(@book, 5);
SELECT book_id, stock_qty FROM inventory WHERE book_id = @book;

-- 3) 余额不足时可先充值（种子 cust01 余额 500，一般无需执行）
-- CALL sp_recharge(@cust, 200.00, @staff, 'e2e demo top-up');

-- 4) 发货：扣款 + 扣库存 + SHIPPED
SET @ship := NULL;
CALL sp_ship_order(@oid, @staff, '顺丰', 'SF-DEMO-001', @ship);

SELECT @ship AS shipment_id;
SELECT order_id, status, payment_status, payable_amount FROM orders WHERE order_id = @oid;
SELECT balance FROM customer WHERE customer_id = @cust;
SELECT book_id, stock_qty FROM inventory WHERE book_id = @book;