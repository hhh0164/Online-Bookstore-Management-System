# 备份与恢复操作记录（报告第八章素材）

## 逻辑备份

```bash
mysqldump -u bookstore_ddl -p --single-transaction --routines --triggers --set-gtid-purged=OFF bookstore > bookstore_backup_YYYYMMDD.sql
```

核对：文件大小、是否含 `CREATE PROCEDURE sp_deduct_stock`。

## 恢复到异库

```sql
CREATE DATABASE bookstore_restore DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

```bash
mysql -u bookstore_ddl -p bookstore_restore < bookstore_backup_YYYYMMDD.sql
```

核验 SQL：

```sql
USE bookstore_restore;
SELECT COUNT(*) FROM book;
SELECT COUNT(*) FROM inventory;
SHOW PROCEDURE STATUS WHERE Db = 'bookstore_restore' AND Name LIKE 'sp_%';
```

## RPO / RTO（示例表述）

- RPO：取决于备份频率（每日全量则最多丢 1 天增量，若仅演示写「单次全量备份」）。
- RTO：恢复脚本执行时间 + 应用重启时间（实测填分钟数）。