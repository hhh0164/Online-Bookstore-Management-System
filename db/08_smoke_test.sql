USE bookstore;

-- 成员 A 联调烟测（在 01–06 执行成功后运行）
SELECT COUNT(*) AS book_count FROM book;
SELECT * FROM v_book_catalog LIMIT 5;
SELECT * FROM v_stock_alert;

SET @sid := NULL;
CALL sp_register_shortage(1, NULL, 'MANUAL', 3, 'smoke test', @sid);
SELECT @sid AS shortage_id;
SELECT quantity FROM shortage_request WHERE shortage_id = @sid;

CALL sp_deduct_stock((SELECT book_id FROM book WHERE isbn = '9787111075776' LIMIT 1), 1);
CALL sp_add_stock((SELECT book_id FROM book WHERE isbn = '9787111075776' LIMIT 1), 1);

SELECT book_id, stock_qty FROM v_book_stock WHERE isbn = '9787111075776';