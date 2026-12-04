USE bookstore;

DROP VIEW IF EXISTS v_book_catalog;
CREATE VIEW v_book_catalog AS
SELECT
  b.book_id,
  b.isbn,
  b.title,
  b.publisher_id,
  p.name AS publisher_name,
  b.series_id,
  s.series_name,
  (
    SELECT GROUP_CONCAT(a.name ORDER BY ba.author_order SEPARATOR ', ')
    FROM book_author ba
    JOIN author a ON a.author_id = ba.author_id
    WHERE ba.book_id = b.book_id
  ) AS authors,
  (
    SELECT GROUP_CONCAT(k.word ORDER BY k.word SEPARATOR ', ')
    FROM book_keyword bk
    JOIN keyword k ON k.keyword_id = bk.keyword_id
    WHERE bk.book_id = b.book_id
  ) AS keywords,
  b.price,
  IFNULL(i.stock_qty, 0) AS stock_qty,
  IFNULL(i.safety_stock, 5) AS safety_stock,
  (
    SELECT MIN(sb.supply_price)
    FROM supplier_book sb
    WHERE sb.book_id = b.book_id AND sb.available = 1
  ) AS min_supply_price,
  b.status
FROM book b
JOIN publisher p ON p.publisher_id = b.publisher_id
LEFT JOIN series s ON s.series_id = b.series_id
LEFT JOIN inventory i ON i.book_id = b.book_id;

DROP VIEW IF EXISTS v_book_stock;
CREATE VIEW v_book_stock AS
SELECT
  b.book_id,
  b.isbn,
  b.title,
  IFNULL(i.stock_qty, 0) AS stock_qty,
  IFNULL(i.safety_stock, 5) AS safety_stock,
  (IFNULL(i.stock_qty, 0) <= IFNULL(i.safety_stock, 5)) AS is_low_stock
FROM book b
LEFT JOIN inventory i ON i.book_id = b.book_id
WHERE b.status = 'ON_SALE';

DROP VIEW IF EXISTS v_stock_alert;
CREATE VIEW v_stock_alert AS
SELECT
  b.book_id,
  b.isbn,
  b.title,
  IFNULL(i.stock_qty, 0) AS stock_qty,
  IFNULL(i.safety_stock, 5) AS safety_stock,
  GREATEST(IFNULL(i.safety_stock, 5) - IFNULL(i.stock_qty, 0), 1) AS shortage_qty
FROM book b
LEFT JOIN inventory i ON i.book_id = b.book_id
WHERE b.status = 'ON_SALE'
  AND IFNULL(i.stock_qty, 0) <= IFNULL(i.safety_stock, 5);

DROP VIEW IF EXISTS v_supplier_catalog;
CREATE VIEW v_supplier_catalog AS
SELECT
  sup.supplier_id,
  sup.name AS supplier_name,
  sb.book_id,
  b.isbn,
  b.title,
  sb.supply_price,
  sb.lead_time_days,
  sb.min_order_qty,
  sb.available
FROM supplier_book sb
JOIN supplier sup ON sup.supplier_id = sb.supplier_id
JOIN book b ON b.book_id = sb.book_id
WHERE sup.status = 'ACTIVE';

DROP VIEW IF EXISTS v_open_shortage;
CREATE VIEW v_open_shortage AS
SELECT
  sr.shortage_id,
  sr.book_id,
  b.isbn,
  b.title,
  sr.source,
  sr.quantity,
  sr.request_date,
  c.name AS customer_name,
  sr.status
FROM shortage_request sr
JOIN book b ON b.book_id = sr.book_id
LEFT JOIN customer c ON c.customer_id = sr.customer_id
WHERE sr.status = 'OPEN';

-- 交易域视图（成员 B 维护；此处提供联调只读基线）
DROP VIEW IF EXISTS v_customer_order_summary;
CREATE VIEW v_customer_order_summary AS
SELECT
  c.customer_id,
  c.login_id,
  c.name,
  COUNT(DISTINCT o.order_id) AS order_count,
  IFNULL(SUM(CASE WHEN o.payment_status = 'PAID' THEN o.payable_amount ELSE 0 END), 0) AS total_spent,
  MAX(o.order_date) AS last_order_date,
  c.balance,
  cl.level_name AS credit_level
FROM customer c
JOIN credit_level cl ON cl.level_id = c.credit_level_id
LEFT JOIN orders o ON o.customer_id = c.customer_id AND o.status <> 'CANCELLED'
GROUP BY c.customer_id, c.login_id, c.name, c.balance, cl.level_name;

DROP VIEW IF EXISTS v_order_shipping;
CREATE VIEW v_order_shipping AS
SELECT
  o.order_id,
  o.order_no,
  o.customer_id,
  o.order_date,
  o.status AS order_status,
  o.payment_status,
  sh.shipment_id,
  sh.shipment_no,
  sh.ship_date,
  sh.carrier,
  sh.tracking_no,
  sh.status AS shipment_status
FROM orders o
LEFT JOIN shipment sh ON sh.order_id = o.order_id;

DROP VIEW IF EXISTS v_customer_consumption;
CREATE VIEW v_customer_consumption AS
SELECT
  o.customer_id,
  DATE_FORMAT(o.order_date, '%Y-%m') AS month,
  COUNT(DISTINCT o.order_id) AS order_count,
  SUM(o.payable_amount) AS total_amount
FROM orders o
WHERE o.status NOT IN ('CANCELLED')
  AND o.payment_status = 'PAID'
GROUP BY o.customer_id, DATE_FORMAT(o.order_date, '%Y-%m');