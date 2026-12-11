# 报告附件索引

> 代码和数据库脚本已在仓库中，报告附件可引用相对路径，不需要复制一份。

| 附件类别 | 位置 |
|---|---|
| 源代码 | `../server/`、`../staff-client/` |
| DDL / 迁移 / 回滚 | `../db/01_schema.sql` ~ `../db/07_rollback.sql`、`../db/migrations/` |
| 交易过程与触发器 | `../db/04_procedures_trading.sql`、`../db/05_triggers_trading.sql` |
| 测试数据 | `../db/06_seed.sql` |
| 自动化测试结果 | `../docs/evidence/自动化测试结果.md` |
| 手工联调记录 | `../docs/evidence/手工联调记录.md` |
| 需求追踪矩阵 | `../docs/需求追踪矩阵.md` |
| 架构/部署/时序图 | `../docs/序号六-成员B.md` 第二节 |
| 性能/备份证据 | `../docs/性能测量记录.md`、`../docs/备份恢复记录.md`（A） |
| 运行/部署说明 | `../docs/开发与运行指南.md`、`../scripts/README.md` |
| AI 使用记录 | 各成员按报告第十节填写 |

## 待补

- 顾客端截图：图书列表、详情、登录、购物车、结算、订单、个人信息；
- 店员端截图：登录、主窗口、订单发货、客户/信用；
- 测试证据截图：`mvn test`、401/403、库存/信用错误、`EXPLAIN ANALYZE`、异库恢复结果。
