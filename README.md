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

- [团队分工方案](docs/团队分工方案.md)
- [数据库设计](docs/数据库设计.md)
- [接口约定](docs/接口约定.md)
- [技术方案（架构与技术栈）](docs/技术方案.md)
- [开发与运行指南](docs/开发与运行指南.md)
- [测试计划与用例](docs/测试计划与用例.md)
- [项目协作约定（CLAUDE.md）](CLAUDE.md)
- [课程设计指导书](<docs/数据库系统原理课程设计指导书删减版 .doc>)
- [综合实验报告模板](docs/综合实验报告模板.docx)

快速开始：先按 [开发与运行指南](docs/开发与运行指南.md) 建库、启动后端和店员客户端。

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

- `db/00`–`08`：建库、表结构、视图、供应链存储过程/触发器、种子与烟测脚本（实验 15）
- `server/`：供应链 REST + 顾客图书浏览（Thymeleaf）+ 店员 Session 登录 + 实验 16 JDBC 示例
- `docs/成员A-刘经纬-报告素材.md`：第三～八章与测试/演示要点（正式报告后写，无需现在截图）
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

Navicat 执行顺序见 [db/README.md](db/README.md)。联调全链路需额外执行 `04_procedures_trading.sql`、`05_triggers_trading.sql`，可参考 `12_e2e_demo.sql`。JDBC 示例需设置环境变量 `BOOKSTORE_DB_PASSWORD` 后运行：

```text
mvn -pl server exec:java -Dexec.mainClass=com.example.bookstore.jdbc.JdbcRawDemo
```
