# 备份与恢复操作说明

本说明对应综合实验报告第八章，以及 `submission/06-备份恢复证据/备份恢复记录.docx` 中的实测记录。

## 逻辑备份

```bash
mysqldump -u bookstore_ddl -p --single-transaction --routines --triggers --set-gtid-purged=OFF bookstore > bookstore_backup.sql
```

导出后核对文件大小，并确认文件中含有 `CREATE PROCEDURE sp_deduct_stock`。

## 恢复到异库

```sql
CREATE DATABASE bookstore_restore DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

```bash
mysql -u bookstore_ddl -p bookstore_restore < bookstore_backup.sql
```

## 恢复后核对

```sql
USE bookstore_restore;
SELECT COUNT(*) FROM book;
SELECT COUNT(*) FROM inventory;
SHOW PROCEDURE STATUS WHERE Db = 'bookstore_restore' AND Name LIKE 'sp_%';
```

2026-12-14 的核对结果为：`book` 与 `inventory` 在原库和恢复库中均为 40 行，恢复库中存在 `sp_deduct_stock`。导入耗时 2.3 秒。
