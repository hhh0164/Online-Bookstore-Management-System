USE bookstore;

-- =============================================================================
-- 端到端完整供应链路径：下单 → 采购 → 到货 → 发货
-- 与店员 Swing / REST 流程一致，便于 TC-PUR-02、TC-DB-03 文字记录。
-- =============================================================================

SET @cust := (SELECT customer_id FROM customer WHERE login_id = 'cust01' LIMIT 1);
SET @book := (SELECT book_id FROM book WHERE isbn = '9787302554321' LIMIT 1);
SET @supplier := (SELECT supplier_id FROM supplier WHERE name = '华中图书批发中心' LIMIT 1);
SET @staff := (SELECT staff_id FROM staff WHERE login_id = 'admin' LIMIT 1);
SET @unit_price := (
  SELECT supply_price FROM supplier_book
  WHERE supplier_id = @supplier AND book_id = @book LIMIT 1);

-- 1) 下单
SET @oid := NULL;
CALL sp_place_order(
  @cust, '武汉市洪山区珞喻路1037号', '测试顾客甲', '13800000001',
  JSON_ARRAY(JSON_OBJECT('book_id', @book, 'quantity', 2)),
  @oid);
SELECT @oid AS order_id, payable_amount, status FROM orders WHERE order_id = @oid;

-- 2) 取与该书相关的 OPEN 缺书（种子可能已有 LOW_STOCK 的 OPEN，下单会累加数量）
SET @shortage := (
  SELECT shortage_id FROM shortage_request
  WHERE book_id = @book AND status = 'OPEN' ORDER BY shortage_id DESC LIMIT 1);
SELECT @shortage AS shortage_id, quantity, status FROM shortage_request WHERE shortage_id = @shortage;

-- 3) 生成采购单并关联缺书
SET @po := NULL;
CALL sp_create_purchase_order(
  @supplier,
  DATE_ADD(CURDATE(), INTERVAL 5 DAY),
  'e2e purchase chain',
  JSON_ARRAY(JSON_OBJECT(
    'book_id', @book,
    'quantity', 10,
    'unit_price', @unit_price,
    'shortage_id', @shortage)),
  @po);
SELECT @po AS po_id, po_no, status, total_amount FROM purchase_order WHERE po_id = @po;

SET @po_item := (SELECT po_item_id FROM purchase_order_item WHERE po_id = @po LIMIT 1);
SELECT @po_item AS po_item_id, quantity, received_qty FROM purchase_order_item WHERE po_item_id = @po_item;

SELECT shortage_id, status, purchase_order_id FROM shortage_request WHERE shortage_id = @shortage;

-- 4) 到货入库
SET @rcpt := NULL;
CALL sp_receive_purchase(
  @po,
  JSON_ARRAY(JSON_OBJECT('po_item_id', @po_item, 'quantity', 10)),
  @rcpt);
SELECT @rcpt AS receipt_id;
SELECT po_id, status FROM purchase_order WHERE po_id = @po;
SELECT shortage_id, status FROM shortage_request WHERE shortage_id = @shortage;
SELECT book_id, stock_qty FROM inventory WHERE book_id = @book;

-- 5) 发货
SET @ship := NULL;
CALL sp_ship_order(@oid, @staff, '顺丰', 'SF-PUR-001', @ship);
SELECT @ship AS shipment_id, status, payment_status FROM orders WHERE order_id = @oid;
SELECT balance FROM customer WHERE customer_id = @cust;