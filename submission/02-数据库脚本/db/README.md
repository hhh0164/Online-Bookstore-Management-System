# 书店数据库脚本

库名：`bookstore`。字符集 `utf8mb4`，排序规则 `utf8mb4_0900_ai_ci`。

存储过程和触发器脚本含 `DELIMITER`，在 Navicat 或 MySQL 客户端中执行。

## 执行顺序

1. `00_create_database.sql`：建库，执行一次，需要 CREATE 权限
2. `01_schema.sql`：建表
3. `02_constraints_indexes.sql`：外键、CHECK、唯一索引和普通索引
4. `03_views.sql`：视图
5. `04_procedures.sql`：供应链存储过程
6. `04_procedures_trading.sql`：交易域存储过程
7. `05_triggers.sql`：供应链触发器
8. `05_triggers_trading.sql`：交易域触发器
9. `06_seed.sql`：信用等级、账号和基础数据

清空后重建时，先执行 `07_rollback.sql`，再从 `01_schema.sql` 执行到 `06_seed.sql`。

## 验证脚本

- `08_smoke_test.sql`：缺书累加，以及扣库存、加库存
- `11_trigger_regression.sql`：第 5 名作者、重复 OPEN 缺书应被拒绝
- `12_e2e_demo.sql`：下单、补库存、发货
- `12_e2e_purchase_chain.sql`：下单、采购、到货、发货
- `09_performance_samples.sql`：性能测量用的 `EXPLAIN ANALYZE`，结果见 `submission/05-执行计划/性能测量记录.docx`
- `10_backup_restore_notes.docx`：备份与恢复步骤，实测结果见 `submission/06-备份恢复证据/备份恢复记录.docx`

## 跨域对象

交易域表和种子已包含在 `01_schema.sql`、`06_seed.sql` 中。供应链对外提供：

- 视图 `v_book_stock`
- 存储过程 `sp_deduct_stock`、`sp_add_stock`、`sp_register_shortage`

交易域存储过程和触发器分别在 `04_procedures_trading.sql`、`05_triggers_trading.sql`。
