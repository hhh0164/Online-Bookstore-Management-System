USE bookstore;

-- 完整性 / 触发器回归（报告 TC-TRG-01、TC-TRG-02）
-- 在 Navicat 中分段执行；预期 ERROR 1038/45000 等，以客户端提示「插入失败」为准。

-- TC-TRG-01：同一图书最多 4 位作者（种子书 book_id=1 已有作者时，先查数量）
SELECT ba.book_id, COUNT(*) AS author_cnt
FROM book_author ba
WHERE ba.book_id = (SELECT book_id FROM book LIMIT 1)
GROUP BY ba.book_id;

-- 若 author_cnt < 4，可先补到 4；再插入第 5 个应失败：
-- INSERT INTO book_author (book_id, author_id, author_order) VALUES (1, 99, 5);

-- TC-TRG-02：不得存在两条 OPEN 缺书（不经 sp_register_shortage 累加）
-- 任选已有 OPEN 的 book_id，直接 INSERT 第二条应失败：
-- INSERT INTO shortage_request (book_id, source, quantity, status, note)
-- VALUES (1, 'MANUAL', 1, 'OPEN', 'should fail');

-- 正确累加方式（应成功，数量增加）：
SET @sid := NULL;
CALL sp_register_shortage(1, NULL, 'MANUAL', 1, 'trigger regression', @sid);
SELECT shortage_id, book_id, quantity, status FROM shortage_request WHERE shortage_id = @sid;