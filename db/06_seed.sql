USE bookstore;

-- 信用等级（成员 B 域基线数据，联调需要）
INSERT INTO credit_level (level_id, level_name, discount_rate, can_overdraft, overdraft_limit, description) VALUES
(1, '一星', 0.9000, 0, 0, '应付 90%，不可透支'),
(2, '二星', 0.8500, 0, 0, '应付 85%，不可透支'),
(3, '三星', 0.8500, 1, 500.00, '应付 85%，可透支 500'),
(4, '四星', 0.8000, 1, 1000.00, '应付 80%，可透支 1000'),
(5, '五星', 0.7500, 1, NULL, '应付 75%，透支不限额')
ON DUPLICATE KEY UPDATE
  level_name = VALUES(level_name),
  discount_rate = VALUES(discount_rate),
  can_overdraft = VALUES(can_overdraft),
  overdraft_limit = VALUES(overdraft_limit),
  description = VALUES(description);

-- 店员 admin（口令见开发指南，此处为 BCrypt 占位哈希，对应演示口令 admin123）
-- 演示口令 admin123（BCrypt，报告与仓库均不写明文口令时可写「见种子脚本哈希」）
INSERT INTO staff (login_id, password_hash, name, role, status) VALUES
('admin', '$2b$10$RevYZ/QfGK6jesadhB8tcuqLfT8rD/9nab3ENq5CDkb..hWoeI6Iu', '系统管理员', 'ADMIN', 1)
ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash), name = VALUES(name);

INSERT INTO customer (login_id, password_hash, name, address, phone, email, balance, credit_level_id, status) VALUES
('cust01', '$2b$10$RevYZ/QfGK6jesadhB8tcuqLfT8rD/9nab3ENq5CDkb..hWoeI6Iu', '测试顾客甲', '武汉市洪山区珞喻路1037号', '13800000001', 'cust01@example.com', 500.00, 3, 'ACTIVE'),
('cust02', '$2b$10$RevYZ/QfGK6jesadhB8tcuqLfT8rD/9nab3ENq5CDkb..hWoeI6Iu', '测试顾客乙', '武汉市武昌区中南路', '13800000002', 'cust02@example.com', 50.00, 1, 'ACTIVE')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO publisher (name, contact_name, phone, email, address) VALUES
('人民邮电出版社', '张老师', '010-11111111', 'contact@ptpress.com.cn', '北京市丰台区'),
('机械工业出版社', '李老师', '010-22222222', 'contact@cmpbook.com', '北京市西城区'),
('清华大学出版社', '王老师', '010-33333333', 'contact@tup.com.cn', '北京市海淀区'),
('华中科技大学出版社', '赵老师', '027-87541110', 'press@hust.edu.cn', '武汉市洪山区'),
('电子工业出版社', '刘老师', '010-44444444', 'contact@phei.com.cn', '北京市万寿路')
ON DUPLICATE KEY UPDATE contact_name = VALUES(contact_name);

INSERT INTO author (name, bio) VALUES
('埃里克·埃文斯', '领域驱动设计'),
('马丁·福勒', '企业应用架构'),
('C.J. Date', '数据库理论'),
('Abraham Silberschatz', '操作系统与数据库'),
('王珊', '数据库系统概论'),
('萨师煊', '数据库系统概论'),
('约瑟夫·霍特', 'JDBC 编程')
ON DUPLICATE KEY UPDATE bio = VALUES(bio);

INSERT INTO series (series_name, description) VALUES
('图灵计算机科学丛书', '经典译本系列'),
('计算机科学丛书', '机械工业引进版'),
('数据库系统原理课程设计', '华科配套')
ON DUPLICATE KEY UPDATE description = VALUES(description);

INSERT INTO keyword (word) VALUES
('数据库'), ('SQL'), ('事务'), ('索引'), ('JDBC'),
('Spring'), ('设计模式'), ('分布式'), ('MySQL'), ('Java')
ON DUPLICATE KEY UPDATE word = VALUES(word);

INSERT INTO supplier (name, contact_name, phone, email, address, status) VALUES
('华中图书批发中心', '陈经理', '027-88880001', 'hz@supplier.com', '武汉市江汉区', 'ACTIVE'),
('学海无涯供应链', '周经理', '021-88880002', 'xh@supplier.com', '上海市浦东新区', 'ACTIVE'),
('文轩网供货仓', '吴经理', '028-88880003', 'wx@supplier.com', '成都市高新区', 'ACTIVE'),
('博库图书配送', '郑经理', '0571-88880004', 'bk@supplier.com', '杭州市余杭区', 'ACTIVE'),
('当当图书直供', '孙经理', '010-88880005', 'dd@supplier.com', '北京市通州区', 'ACTIVE')
ON DUPLICATE KEY UPDATE contact_name = VALUES(contact_name);

-- 30 本样例书（简化 ISBN）
INSERT INTO book (isbn, title, publisher_id, series_id, price, publish_date, description, status) VALUES
('9787111213826', '领域驱动设计', 2, 2, 89.00, '2016-05-01', 'DDD 经典', 'ON_SALE'),
('9787111547425', '数据库系统概念', 2, 2, 99.00, '2018-09-01', 'Silberschatz 第7版', 'ON_SALE'),
('9787111075776', '数据库系统概论', 1, NULL, 45.00, '2014-03-01', '王珊萨师煊', 'ON_SALE'),
('9787111407010', '企业应用架构模式', 2, 2, 79.00, '2010-07-01', 'Martin Fowler', 'ON_SALE'),
('9787111617136', 'MySQL必知必会', 1, NULL, 49.00, '2019-01-01', '入门 MySQL', 'ON_SALE'),
('9787115545389', 'Spring Boot 实战', 1, NULL, 89.00, '2022-06-01', 'Spring Boot 3', 'ON_SALE'),
('9787302554321', '数据库系统原理', 3, 3, 56.00, '2020-08-01', '华科教材', 'ON_SALE'),
('9787302578910', 'Java 核心技术', 3, NULL, 128.00, '2019-11-01', 'Core Java', 'ON_SALE'),
('9787121310920', '深入理解计算机系统', 5, NULL, 139.00, '2016-11-01', 'CSAPP', 'ON_SALE'),
('9787115428028', '设计模式', 1, 1, 79.00, '2016-04-01', 'GoF', 'ON_SALE'),
('9787302001001', '算法导论', 3, NULL, 128.00, '2012-01-01', 'CLRS', 'ON_SALE'),
('9787302001002', '编译原理', 3, NULL, 88.00, '2015-06-01', '龙书', 'ON_SALE'),
('9787302001003', '操作系统概念', 2, 2, 98.00, '2018-03-01', 'OS 教材', 'ON_SALE'),
('9787302001004', '计算机网络', 1, NULL, 59.00, '2020-02-01', '谢希仁', 'ON_SALE'),
('9787302001005', '软件工程', 4, NULL, 42.00, '2019-09-01', '华科版', 'ON_SALE'),
('9787302001006', '数据结构 C++', 3, NULL, 65.00, '2017-05-01', '线性表树图', 'ON_SALE'),
('9787302001007', '离散数学', 4, NULL, 48.00, '2016-08-01', '数学基础', 'ON_SALE'),
('9787302001008', 'Python 编程', 1, NULL, 79.00, '2021-04-01', '入门 Python', 'ON_SALE'),
('9787302001009', 'Linux 命令行', 5, NULL, 55.00, '2020-11-01', '运维入门', 'ON_SALE'),
('9787302001010', 'Redis 设计与实现', 1, NULL, 79.00, '2019-07-01', 'NoSQL', 'ON_SALE'),
('9787302001011', '高性能 MySQL', 1, NULL, 118.00, '2018-12-01', 'DBA', 'ON_SALE'),
('9787302001012', 'SQL 必知必会', 1, NULL, 39.00, '2015-01-01', 'SQL 入门', 'ON_SALE'),
('9787302001013', 'Java 并发编程', 2, NULL, 69.00, '2016-10-01', 'JUC', 'ON_SALE'),
('9787302001014', 'Effective Java', 2, 2, 89.00, '2019-03-01', '最佳实践', 'ON_SALE'),
('9787302001015', '重构', 2, 2, 69.00, '2010-01-01', '改善代码', 'ON_SALE'),
('9787302001016', '代码整洁之道', 2, NULL, 59.00, '2011-06-01', 'Clean Code', 'ON_SALE'),
('9787302001017', '人月神话', 2, NULL, 45.00, '2014-04-01', '软件管理', 'ON_SALE'),
('9787302001018', '敏捷软件开发', 2, 2, 88.00, '2013-02-01', '敏捷', 'ON_SALE'),
('9787302001019', 'UML 用户指南', 2, NULL, 75.00, '2006-05-01', '建模', 'ON_SALE'),
('9787302001020', '分布式系统原理', 3, NULL, 92.00, '2022-01-01', '分布式', 'ON_SALE'),
('9787302001021', '微服务设计', 1, NULL, 69.00, '2020-06-01', 'Microservices', 'ON_SALE'),
('9787302001022', 'Kubernetes 实战', 5, NULL, 89.00, '2021-09-01', 'K8s', 'ON_SALE'),
('9787302001023', '云原生应用架构', 1, NULL, 79.00, '2022-03-01', 'Cloud Native', 'ON_SALE'),
('9787302001024', '信息安全概论', 4, NULL, 52.00, '2018-08-01', '安全', 'ON_SALE'),
('9787302001025', '机器学习', 3, NULL, 88.00, '2019-05-01', 'AI 入门', 'ON_SALE'),
('9787302001026', '深度学习', 3, NULL, 128.00, '2020-07-01', 'DL', 'ON_SALE'),
('9787302001027', '数据仓库与挖掘', 1, NULL, 58.00, '2017-11-01', 'DW', 'ON_SALE'),
('9787302001028', '大数据技术原理', 3, NULL, 68.00, '2021-01-01', 'Big Data', 'ON_SALE'),
('9787302001029', 'Hive 编程指南', 5, NULL, 72.00, '2016-12-01', 'Hive', 'ON_SALE'),
('9787302001030', 'Spark 快速大数据分析', 1, NULL, 79.00, '2018-05-01', 'Spark', 'ON_SALE')
ON DUPLICATE KEY UPDATE title = VALUES(title), price = VALUES(price);

INSERT INTO book_author (book_id, author_id, author_order)
SELECT b.book_id, a.author_id, 1
FROM book b
JOIN author a ON (
  (b.isbn = '9787111213826' AND a.name = '埃里克·埃文斯') OR
  (b.isbn = '9787111547425' AND a.name = 'Abraham Silberschatz') OR
  (b.isbn = '9787111075776' AND a.name = '王珊') OR
  (b.isbn = '9787111407010' AND a.name = '马丁·福勒') OR
  (b.isbn = '9787115545389' AND a.name = '约瑟夫·霍特')
)
ON DUPLICATE KEY UPDATE author_id = VALUES(author_id);

INSERT INTO book_keyword (book_id, keyword_id)
SELECT b.book_id, k.keyword_id
FROM book b
JOIN keyword k ON k.word IN ('数据库', 'SQL', 'MySQL', 'Java', 'Spring', '事务')
WHERE b.isbn IN ('9787111547425', '9787111075776', '9787111617136', '9787115545389', '9787302554321', '9787302578910')
ON DUPLICATE KEY UPDATE keyword_id = VALUES(keyword_id);

INSERT INTO supplier_book (supplier_id, book_id, supply_price, lead_time_days, min_order_qty, available)
SELECT sup.supplier_id, b.book_id,
  ROUND(b.price * 0.65, 2), 3, 5, 1
FROM supplier sup
CROSS JOIN book b
WHERE sup.name IN ('华中图书批发中心', '学海无涯供应链')
ON DUPLICATE KEY UPDATE supply_price = VALUES(supply_price);

INSERT INTO inventory (book_id, stock_qty, safety_stock, location)
SELECT b.book_id,
  CASE b.isbn
    WHEN '9787111617136' THEN 2
    WHEN '9787302554321' THEN 0
    WHEN '9787111075776' THEN 8
    ELSE 20
  END,
  5,
  'A区'
FROM book b
ON DUPLICATE KEY UPDATE
  stock_qty = VALUES(stock_qty),
  safety_stock = VALUES(safety_stock);

INSERT INTO shortage_request (book_id, customer_id, source, quantity, status, note)
SELECT b.book_id, NULL, 'LOW_STOCK', 10, 'OPEN', '种子：无库存教材'
FROM book b WHERE b.isbn = '9787302554321'
  AND NOT EXISTS (SELECT 1 FROM shortage_request sr WHERE sr.book_id = b.book_id AND sr.status = 'OPEN');