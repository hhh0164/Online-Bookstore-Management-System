# 项目协作说明

## Git 提交与推送

每完成一个阶段（例如实验 15 数据库设计、实验 16 JDBC 原型、实验 17 主功能/测试/报告完成，或一次明确的文档整理），在确认本阶段工作已完成、可交付后，主动执行 Git 提交并推送：

1. **先检查再提交**：运行 `git status`、`git diff`，只暂存本阶段相关的文件，不要盲目 `git add -A`。
2. **排除敏感/临时文件**：不提交 `target/`、`*.class`、IDE 配置、`application-local.yml`、真实数据库口令、日志、Office 临时文件（`~$*`）等；确认 `.gitignore` 生效。
3. **写清提交信息**：使用能说明阶段的 Conventional Commits 风格，例如：
   - `feat(db): 完成实验 15 建表、视图与存储过程`
   - `feat(app): 实现顾客下单与店员发货`
   - `test: 补充事务回滚与并发扣库存测试`
   - `docs: 更新分工、技术栈与应用架构`
4. **分支处理**：本项目直接在 `main` 分支上提交和推送，不创建阶段分支；除非用户当次明确要求使用其他分支。
5. **推送并报告**：提交后推送到 `origin main`；推送前如远端有更新，先 `git pull --rebase`，不要强推。推送完成后报告分支名、commit hash、提交文件和推送结果。若推送失败，保留本地提交并说明原因，不要强推或改写历史。
6. **署名**：提交信息末尾按当前环境要求添加：
   `Co-Authored-By: Claude Code <noreply@anthropic.com>`

以下情况**不要**提交/推送：

- 阶段工作尚未完成，或构建/测试失败且未修复；
- 用户明确说“暂时不要提交”；
- 提交内容包含真实口令、密钥或其他敏感信息；
- 远程仓库不存在或无推送权限——此时只报告状态，不要擅自改远端配置。

## 同步远端更新

每次开始工作前、提交前，主动检查并拉取远端更新：

1. 运行 `git fetch origin`，查看 `origin/main` 是否有新提交。
2. 如果远端有更新，直接执行 `git pull --rebase origin main`，不要等用户提醒。
3. 拉取前先处理工作区：已完成的改动先提交；未完成的改动用 `git stash` 或临时提交，**禁止** `git reset --hard` 丢弃本地内容。
4. 拉取后运行 `mvn test`（至少 `mvn -DskipTests package`），确认构建通过再继续。
5. 如果冲突无法自动解决，停止并报告，不要强推、不要覆盖他人改动。

## 当前实现范围（成员 B）

本仓库当前按 [团队分工方案](docs/团队分工方案.md) 实现**成员 B** 的部分，不实现成员 A 的供应链模块，除非为联调提供最小桩数据/接口。

### B 负责的范围

- 认证与会话：`staff` 登录、顾客登录、`/api/**` 与 `/web/**` 拦截器、BCrypt、角色权限。
- 客户与信用：`customer`、`credit_level`、`account_transaction`、注册/充值/信用等级调整。
- 订单与发货：`orders`、`order_item`、`shipment`、`shipment_item`，`sp_place_order`、`sp_ship_order`、`sp_cancel_order` 等。
- 顾客 Web：`/web/**` 注册登录、图书浏览接入、购物车、下单、订单、个人中心。
- 店员 Swing：订单/发货/客户/信用相关界面；认证与 `ApiClient` 骨架。
- 测试与部署：B 域单元/集成/手工测试、端到端联调、部署说明。
- 公共基础中 B 牵头部分：统一响应/异常、`ApiClient`/`Session`、B 域种子数据。

### 不在当前范围

- 图书/作者/关键字/出版社/丛书、库存、缺书、采购、到货、供应商（成员 A）。
- 需要 A 的数据时，按 [接口约定](docs/接口约定.md) 的契约调用或先用 Mock/桩数据，不要擅自实现 A 的模块。
- 不覆盖 A 负责的文件；共享文件（`pom.xml`、`application.yml`、公共 DTO、异常处理）改动前先确认。

### 共享契约

- 数据库以 [数据库设计](docs/数据库设计.md) 和 `db/` 脚本为准；B 负责 `staff`、`credit_level`、`customer`、`account_transaction`、`orders`、`order_item`、`shipment`、`shipment_item`、`audit_log`。
- 接口以 [接口约定](docs/接口约定.md) 为准；B 负责 auth/customer/order/shipment 相关路径。
- 跨域调用通过 Service/接口边界，不直接改 A 的表。
- 当前骨架已包含 `server`、`staff-client`、`db`；实现时按包结构放置，不要另起一套目录。

## 当前环境

- 本机 JDK 25，Maven 编译目标为 Java 21；JDK 21 暂未安装。已实测 Spring Boot 3.5.16 在 JDK 25 上可启动，后续若遇兼容性问题再安装 JDK 21。
- MySQL 8.0.46 正在运行；`bookstore` 库和 `bookstore_app`/`bookstore_ddl` 账号已由用户创建。
- 后端默认端口 8080；MySQL 3306 只用于本机/内网，不提交真实口令。
