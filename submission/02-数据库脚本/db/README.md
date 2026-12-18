# 书店数据库脚本（实验 15）

## 执行顺序

在 Navicat 或 MySQL 客户端中依次执行（存储过程/触发器含 `DELIMITER`，不要用 Spring `spring.sql.init` 自动跑）：

1. `00_create_database.sql`（仅需一次，需 CREATE 权限）
2. `01_schema.sql`
3. `02_constraints_indexes.sql`
4. `03_views.sql`
5. `04_procedures.sql`
6. `04_procedures_trading.sql`（交易域，成员 B 主责，联调需要）
7. `05_triggers.sql`
8. `05_triggers_trading.sql`
9. `06_seed.sql`

验证与报告素材（可选，按编号执行）：

- `08_smoke_test.sql` — 烟测
- `11_trigger_regression.sql` — 触发器/缺书累加回归
- `12_e2e_demo.sql` — 交易 E2E 快速路径（下单 → `sp_add_stock` → 发货）
- `12_e2e_purchase_chain.sql` — 完整路径（下单 → 采购 → 到货 → 发货）
- `09_performance_samples.sql` — 性能 `EXPLAIN ANALYZE`（结果填 `docs/性能测量记录.md`）
- `10_backup_restore_notes.md` — 备份恢复步骤（记录填 `docs/备份恢复记录.md`）

开发环境重建：`07_rollback.sql` 后再从 `01` 开始。

## 联调约定（成员 B）

交易域表与种子在 `01`/`06` 中已包含基线，便于外键与 `shortage_request.customer_id` 联调。

成员 A 冻结的跨域接口：

- 视图 `v_book_stock`
- 存储过程 `sp_deduct_stock`、`sp_add_stock`、`sp_register_shortage`

成员 B 在应用层调用上述过程；交易域存储过程/触发器见 `04_procedures_trading.sql`、`05_triggers_trading.sql`。

## 个人联调库

可与队友共用库名 `bookstore`，或在本地使用 `bookstore_a` 等别名：复制 `00_create_database.sql` 中的库名后整套脚本一致替换即可。