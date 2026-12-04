# 数据库脚本

脚本由数据库负责人按 [数据库设计](../docs/数据库设计.md) 在 M1 阶段补齐；当前为骨架占位。

## 执行顺序

```text
01_schema.sql
02_constraints_indexes.sql
03_views.sql
04_procedures.sql
05_triggers.sql
06_seed.sql
```

`07_rollback.sql` 只在开发/测试库使用，不要在生产/共享库执行。

## 归属

- A：图书、作者、关键字、出版社、丛书、库存、缺书、采购、到货、供应商相关表。
- B：`staff`、`credit_level`、`customer`、`account_transaction`、`orders`、`order_item`、`shipment`、`shipment_item`、`audit_log` 及交易域过程/触发器。

共享表结构变更先双方确认，再新增 `db/migrations/Vxx__描述.sql`。

## 执行

```bash
mysql -u bookstore_ddl -p bookstore < db/01_schema.sql
mysql -u bookstore_ddl -p bookstore < db/02_constraints_indexes.sql
mysql -u bookstore_ddl -p bookstore < db/03_views.sql
mysql -u bookstore_ddl -p bookstore < db/04_procedures.sql
mysql -u bookstore_ddl -p bookstore < db/05_triggers.sql
mysql -u bookstore_ddl -p bookstore < db/06_seed.sql
```

存储过程脚本含 `DELIMITER`，用 MySQL CLI/Workbench 执行，不要交给 Spring Boot `spring.sql.init`。
