USE bookstore;

-- 端到端联调样例（需已执行 04_procedures_trading.sql、05_triggers_trading.sql）
-- 顾客 cust01 下单 → 缺书（若库存不足）→ 店员采购到货 → 发货扣款

SET @cust := (SELECT customer_id FROM customer WHERE login_id = 'cust01' LIMIT 1);
SET @book := (SELECT book_id FROM book WHERE isbn = '9787302554321' LIMIT 1);

SET @oid := NULL;
CALL sp_place_order(
  @cust, '武汉市洪山区珞喻路1037号', '测试顾客甲', '13800000001',
  JSON_ARRAY(JSON_OBJECT('book_id', @book, 'quantity', 2)),
  @oid);
SELECT @oid AS new_order_id, payable_amount, payment_status, status FROM orders WHERE order_id = @oid;

SELECT shortage_id, book_id, quantity, status FROM shortage_request WHERE book_id = @book AND status = 'OPEN';

-- 到货后再次查看库存
SELECT book_id, stock_qty FROM inventory WHERE book_id = @book;

SET @ship := NULL;
CALL sp_ship_order(@oid, 1, '顺丰', 'SF-DEMO-001', @ship);
SELECT @ship AS shipment_id;
SELECT order_id, status, payment_status FROM orders WHERE order_id = @oid;
SELECT balance FROM customer WHERE customer_id = @cust;