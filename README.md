# 网上书店管理系统

数据库系统原理课程设计，对应实验 15（数据库设计）、实验 16（数据库应用开发）、实验 17（综合实验）。

## 技术路线

- 后端：Java 21 + Spring Boot 3.5.x + Spring MVC + Spring JDBC（`JdbcTemplate`）
- 数据库：MySQL 8.0，使用视图、存储过程、触发器
- 店员端：Java Swing 桌面客户端（C/S），通过 `/api/**` 调用后端
- 顾客端：Thymeleaf + Bootstrap（B/S），通过 `/web/**` 访问
- 认证：Session + `HandlerInterceptor` + BCrypt
- 构建：Maven 多模块（`server` + `staff-client`）

## 文档

> 提交附件见 [submission/README.md](submission/README.md)；不提交的内部文档在 `docs/internal/`。

- [团队分工方案](docs/internal/团队分工方案.md)
- [数据库设计](docs/internal/数据库设计.md)
- [接口约定](docs/internal/接口约定.md)
- [技术方案（架构与技术栈）](docs/internal/技术方案.md)
- [开发与运行指南](submission/07-运行部署说明/开发与运行指南.md)
- [测试计划与用例](docs/internal/测试计划与用例.md)
- [综合实验报告（Markdown）](docs/综合实验报告.md)
- [综合实验报告（Word）](docs/综合实验报告.docx)
- [性能测量记录](submission/05-执行计划/性能测量记录.md)
- [备份恢复记录](submission/06-备份恢复证据/备份恢复记录.md)
- [项目协作约定（CLAUDE.md）](CLAUDE.md)
- [课程设计指导书](<docs/internal/数据库系统原理课程设计指导书删减版 .doc>)
- [综合实验报告模板](docs/internal/综合实验报告模板.docx)

快速开始：先按 [开发与运行指南](submission/07-运行部署说明/开发与运行指南.md) 建库、启动后端和店员客户端。

## 可用账号（演示环境）

当前本机数据库中可登录的应用账号如下，统一演示口令均为 `admin123`：

| 端 | 登录名 | 口令 | 角色/状态 | 说明 |
|---|---|---|---|---|
| 店员端（Swing） | `admin` | `admin123` | ADMIN，启用 | 系统管理员 |
| 顾客端（浏览器） | `cust01` | `admin123` | 测试顾客甲，ACTIVE | 信用等级 1，余额 341.05 |
| 顾客端（浏览器） | `cust02` | `admin123` | 测试顾客乙，ACTIVE | 信用等级 1，余额 50.00 |

- 顾客端登录地址：`http://localhost:8080/web/login`
- 店员端启动后使用 `admin / admin123` 登录；接口登录路径为 `/api/auth/login`
- 以上仅为演示口令，不要用于真实环境；数据库账号与口令在本地 `application-local.yml` 配置，不写入 README 或提交仓库。

## Windows 一键启动

```bat
start-bookstore.bat
```

可选：

```bat
start-bookstore.bat -Build        # 强制重新构建
start-bookstore.bat -NoClient     # 只启动后端
start-bookstore.bat -Stop         # 停止脚本启动的服务
```

脚本说明见 [scripts/README.md](scripts/README.md)。需要先配置好 `application-local.yml` 并初始化数据库。

## 当前进度（成员 A）

- `db/00`–`12`：建库、表结构、视图、供应链/交易域存储过程与触发器、种子、烟测与联调脚本
- `server/`：供应链 REST + 顾客图书浏览（Thymeleaf）+ 店员 Session 登录 + 实验 16 JDBC 示例
- `staff-client/`：店员 Swing（登录 + 图书/库存/缺书/采购到货），`CookieManager` 调 `/api/**`

## 当前进度（成员 B）

- `db/04_procedures_trading.sql`、`db/05_triggers_trading.sql`：客户、下单、发货、取消及交易域触发器
- `server/`：`/api/orders`、`/api/customers`，顾客登录/注册、购物车、结算、订单、个人信息
- `staff-client/`：订单/发货、客户充值面板

### 启动店员端

1. 先启动 `BookstoreApplication`（后端 8080）。
2. IDEA 运行 `com.example.staff.StaffClientApp`，或：

```text
mvn -pl staff-client package
java -jar staff-client/target/staff-client-0.1.0-SNAPSHOT.jar
```

可选环境变量：`BOOKSTORE_API_URL`（默认 `http://localhost:8080`）。

Navicat 执行顺序见 [db/README.md](db/README.md)。联调全链路需额外执行 `04_procedures_trading.sql`、`05_triggers_trading.sql`，可参考 `12_e2e_demo.sql`。JDBC 示例需设置环境变量 `BOOKSTORE_DB_USER=bookstore_app` 和 `BOOKSTORE_DB_PASSWORD`（或在 JVM 参数中传入）后运行：

```text
mvn -pl server exec:java -Dexec.mainClass=com.example.bookstore.jdbc.JdbcRawDemo
```

事务回滚示例（参数：bookId、数量）：

```text
mvn -pl server exec:java -Dexec.mainClass=com.example.bookstore.jdbc.JdbcStockTransactionDemo
```
