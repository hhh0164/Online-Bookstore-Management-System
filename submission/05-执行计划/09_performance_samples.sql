USE bookstore;

-- 实验 17 / 报告第七章：各执行 5 次以上取平均，并保存 EXPLAIN ANALYZE 输出
-- 1) 书名模糊（课程基线，索引利用有限）
EXPLAIN ANALYZE
SELECT book_id, title, price FROM book WHERE title LIKE '%数据库%' AND status = 'ON_SALE';

-- 2) 前缀匹配（对比优化）
EXPLAIN ANALYZE
SELECT book_id, title, price FROM book WHERE title LIKE '数据库%' AND status = 'ON_SALE';

-- 3) 低库存视图
EXPLAIN ANALYZE SELECT * FROM v_stock_alert;

-- 4) 开放缺书
EXPLAIN ANALYZE SELECT * FROM v_open_shortage ORDER BY request_date DESC;

-- 5) 目录聚合视图（较重）
EXPLAIN ANALYZE SELECT book_id, title, authors, keywords FROM v_book_catalog LIMIT 20;