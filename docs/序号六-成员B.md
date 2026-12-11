# 序号六 · 成员 B 报告材料

> 用途：合并进《数据库系统原理综合实验报告》第五、六、九、十、十一、十二节。
> 成员 B：姓名、学号、班级待本人填写。
> 代码基线：`main`，报告冻结标签 `v1.0`（以 `git show v1.0 --oneline -s` 为准）。
> **数据说明**：`docs/版本冻结.md` 记录 41 本图书；本机 2026-12-11 实际查询为 40 本、6 个订单，`cust01` 余额 341.05。合并报告前需与 A 统一采用同一份冻结数据；本文测试记录按本机实际执行结果填写。

## 一、需求追踪（成员 B 部分）

| 需求编号 | 需求 | 数据库对象 | 接口/页面 | 测试用例 |
|---|---|---|---|---|
| R-AUTH-01 | 店员/顾客登录、Session、角色 | `staff`、`customer` | `/api/auth/**`、`/web/login`、`/web/register` | TC-B-AUTH-01 ~ 09 |
| R-CUS-01 | 顾客注册、登录、个人信息 | `customer` | `/web/profile`、`/web/register`、`/api/customers` | TC-B-CUS-02、TC-B-AUTH-03/04 |
| R-CUS-02 | 账户余额、信用等级、充值 | `customer`、`credit_level`、`account_transaction` | `/api/credit-levels`、`/api/customers/{id}/recharge`、`/api/customers/{id}/credit-level` | TC-B-CUS-01、TC-B-SHP-02 |
| R-ORD-01 | 购物车、下单、订单查询、取消 | `orders`、`order_item` | `/web/cart/**`、`/web/checkout`、`/api/orders` | TC-B-CART-01/02/03、TC-B-ORD-01/03/04 |
| R-ORD-02 | 库存不足生成缺书 | `shortage_request` | 下单/结算 | TC-B-ORD-02 |
| R-SHP-01 | 发货扣款、扣库存、发货单 | `orders`、`shipment`、`shipment_item`、`account_transaction` | `/api/orders/{id}/ship`、`/web/orders/{id}` | TC-B-SHP-01、TC-B-TX-01/02 |
| R-SEC-01 | 登录鉴权、参数化 SQL、最小权限 | `staff`、`customer`、应用账户 | `/api/**`、`/web/**` | TC-B-AUTH-08/09、TC-B-SEC-01/02 |

## 二、应用设计与实现（第五节补充）

### 2.1 架构图

```mermaid
flowchart LR
    Staff["店员 Swing 客户端"] -->|"HTTP/JSON /api/**"| API["Spring Boot Controller"]
    Browser["顾客浏览器"] -->|"HTTP /web/**"| WEB["Spring MVC + Thymeleaf"]
    API --> SERVICE["Service 层 @Transactional"]
    WEB --> SERVICE
    SERVICE --> DAO["DAO：JdbcTemplate / SimpleJdbcCall"]
    DAO --> MYSQL[("MySQL 8.0")]
```

### 2.2 部署图

```mermaid
flowchart LR
    Staff["店员 PC<br/>staff-client.jar"] -->|"HTTP 8080"| APP["Spring Boot 应用<br/>server.jar"]
    Customer["顾客设备<br/>浏览器"] -->|"HTTP 8080"| APP
    APP -->|"JDBC 3306"| DB[("MySQL 8.0<br/>bookstore")]
```

### 2.3 下单时序

```mermaid
sequenceDiagram
    participant C as 顾客浏览器
    participant W as CheckoutController
    participant S as OrderService
    participant P as sp_place_order
    participant DB as MySQL
    C->>W: POST /web/checkout
    W->>S: placeOrder(customerId, address, items)
    S->>P: CALL sp_place_order(..., itemsJson, @orderId)
    P->>DB: 写订单/明细；库存不足写缺书
    DB-->>P: orderId
    P-->>S: orderId
    S-->>W: orderId
    W-->>C: redirect /web/orders/{id}
```

### 2.4 发货时序

```mermaid
sequenceDiagram
    participant UI as Swing OrderPanel
    participant A as OrderController
    participant S as OrderService
    participant P as sp_ship_order
    participant DB as MySQL
    UI->>A: POST /api/orders/{id}/ship
    A->>S: ship(id, staffId, carrier, trackingNo)
    S->>P: CALL sp_ship_order(...)
    P->>DB: 校验信用 -> 扣余额 -> 扣库存 -> 写发货单
    alt 库存或信用不足
        P-->>S: SIGNAL 业务错误
        S-->>A: DataAccessException
        A-->>UI: 409 + 错误码
        S->>DB: 事务回滚
    else 成功
        P-->>S: shipmentId
        S-->>A: orderStatus/paymentStatus
        A-->>UI: 200
    end
```

### 2.5 成员 B 的代码边界

- `service/trading`：`CustomerAuthService`、`CustomerService`、`OrderService`；
- `dao/trading`：`CustomerDao`、`OrderDao`；
- `api`：`OrderController`、`CustomerController`、`CreditLevelController`；
- `web`：`CartWebController`、`CustomerAuthController`、`CustomerOrderWebController`、`CustomerProfileController`；
- `staff-client/ui`：`OrderPanel`、`CustomerPanel`，以及公共 `LoginDialog`、`ApiClient` 的协作维护；
- 数据库交易过程：`04_procedures_trading.sql`、`05_triggers_trading.sql`。

## 三、正式测试记录（第六节补充）

> 证据：自动化测试报告 `server/target/surefire-reports`；手工结果见 [手工联调记录](evidence/手工联调记录.md)。

| 编号 | 需求 | 前置/步骤 | 预期 | 实际 | 结论 |
|---|---|---|---|---|---|
| TC-B-AUTH-01 | R-AUTH-01 | `admin` 正确口令登录 `/api/auth/login` | 200，Session 有 staffId | 200，返回 ADMIN | 通过 |
| TC-B-AUTH-02 | R-AUTH-01 | 错误密码登录 | 401 | 401 `UNAUTHORIZED` | 通过 |
| TC-B-AUTH-03 | R-AUTH-01 | `cust01` 登录 `/web/login` | 302 到图书页，Session 有 customerId | 302 `/web/books` | 通过 |
| TC-B-AUTH-04 | R-SEC-01 | 未登录访问 `/api/orders`、`/web/cart` | API 401 JSON；页面跳登录 | 401；302 `/web/login` | 通过 |
| TC-B-CUS-01 | R-CUS-02 | `GET /api/credit-levels`；cust02 一星→四星→一星 | 5 个等级；更新 200 | 5 个等级；两次更新 200 | 通过 |
| TC-B-CUS-02 | R-CUS-01 | cust02 修改姓名/地址/电话/邮箱 | 回显新值 | 保存成功，测试后恢复种子 | 通过 |
| TC-B-CART-01 | R-ORD-01 | 加购书1×1、书2×2；改书2为1；移除；清空 | 287→188；移除/清空正确 | 与预期一致 | 通过 |
| TC-B-CART-02 | R-ORD-01 | 打开 `/web/checkout` | 显示明细、合计、顾客信息 | 200，合计 287.00 | 通过 |
| TC-B-CART-03 | R-ORD-01 | 提交结算 | 清空购物车并跳订单 | 302 `/web/orders/{id}`，cart 移除 | 通过 |
| TC-B-ORD-01 | R-ORD-01 | 顾客提交订单 | 生成订单/明细 | 订单 CREATED | 通过 |
| TC-B-ORD-02 | R-ORD-02 | 购买零库存书 2 本 | 生成订单和缺书 | 订单 CREATED；发货返回 `STOCK_NOT_ENOUGH` | 通过 |
| TC-B-ORD-03 | R-ORD-01 | 取消 CREATED 订单 | 订单 CANCELLED | 订单 2/5/6 CANCELLED | 通过 |
| TC-B-ORD-04 | R-ORD-01 | 取消 SHIPPED 订单 | 拒绝 | `OrderServiceTest` 抛 `ORDER_NOT_SHIPPABLE` | 通过 |
| TC-B-SHP-01 | R-SHP-01 | 店员发货 | 扣款、扣库存、SHIPPED | 订单 1/4 `SHIPPED/PAID`；库存/余额/流水正确 | 通过 |
| TC-B-SHP-02 | R-CUS-02 | 顾客余额不足且不可透支时发货 | 拒绝并回滚 | `ERROR 1644 credit limit exceeded`，事务回滚，无数据残留 | 通过 |
| TC-B-TX-01 | R-SHP-01 | 库存不足发货 | 整笔回滚 | 订单仍 `CREATED/UNPAID`，无发货单/付款流水 | 通过 |
| TC-B-TX-02 | R-SHP-01 | 两订单并发发货，库存 2 | 只有一单成功 | 订单 4 成功、订单 5 失败；库存 0；余额只扣一次 | 通过 |
| TC-B-SEC-01 | R-SEC-01 | CLERK 调信用等级接口 | 403 | `FORBIDDEN`，Service 未调用 | 通过 |
| TC-B-SEC-02 | R-SEC-01 | 登录/查询参数注入 | 不改变 SQL 结构 | 登录 401；查询 0 条；无 500 | 通过 |

## 四、问题排查（第九节补充，成员 B 三则）

### 4.1 另一台机器无法访问顾客端

- 现象：同热点下 `ping` 主机通，`Test-NetConnection <host> -Port 8080` 失败。
- 证据：主机自行访问 `http://192.168.196.38:8080/web/books` 返回 200；网络类型为 Public；无 8080 入站规则。
- 原因：Windows 防火墙/联想火绒安全软件拦截 Java 入站 TCP。
- 处理：管理员添加 8080 入站规则，并在安全软件放行 `java.exe`；不要开放 3306。
- 防复发：演示前用 `Test-NetConnection` 检查端口，只允许专用网络访问。

### 4.2 并发发货出现超卖风险

- 现象：库存 2 的书，两笔订单并发发货，可能都读到“库存足够”。
- 证据：并发测试订单 4/5，订单 4 成功，订单 5 返回 `STOCK_NOT_ENOUGH`；库存最终 0。
- 原因：普通“先查再减”存在竞态。
- 处理：`sp_deduct_stock` 使用 `UPDATE ... WHERE stock_qty >= ?` 原子扣减并检查影响行数；失败 `SIGNAL`，Spring 回滚整笔发货。
- 防复发：多本书按 `book_id` 升序处理，发货事务保持短小。

### 4.3 发货失败后残留付款/发货数据

- 现象：库存或信用校验失败时，担心已经扣款或生成发货单。
- 证据：订单 3 库存不足发货后仍为 `CREATED/UNPAID`，余额 424.35 不变，无 shipment/payment 行；信用不足事务测试同样无残留。
- 原因：事务边界必须覆盖扣款、扣库存、写发货单。
- 处理：`OrderService.ship` 加 `@Transactional(rollbackFor = Exception.class)`；存储过程内不写 `COMMIT`。
- 防复发：所有跨表写操作放在同一 Service 事务中，异常统一回滚。

## 五、生成式 AI 使用披露（第十节，成员 B）

> 请本人按实际使用情况补全；不得只写“用于辅助”。

| 项目 | 内容 |
|---|---|
| 工具/模型 | Claude Code（实际模型以会话记录为准） |
| 日期 | 2026年12月 |
| 用途 | 成员 B 交易域代码、顾客 Web、Swing 面板、测试与文档整理 |
| 关键提示词 | 待本人补充（例如“实现顾客登录/购物车/下单/发货并补测试”） |
| 原始输出摘要 | 生成代码/测试/文档草稿；具体以 Git 提交为准 |
| 发现的问题 | 合并冲突、未使用字段/导入、页面过滤条件不一致等，已人工修正 |
| 人工修改与验证 | 逐项对照 `docs/接口约定.md`、运行 `mvn test`、手工 E2E 和数据库查询 |
| 责任 | 成员 B 对最终提交和报告内容负责 |

## 六、个人贡献（第十一节，成员 B）

| 类型 | 内容 | 代表提交 |
|---|---|---|
| 数据库交易域 | `customer`、`credit_level`、`orders`、`order_item`、`shipment`、`shipment_item` 等对象的过程/触发器接入 | `e835a0d`、`890aa37`、`7250d6e` |
| 后端 | `OrderService/OrderDao`、`CustomerService/CustomerDao`、`OrderController`、`CustomerController`、`CreditLevelController` | `7250d6e`、`dc13a5d` |
| 顾客 Web | 登录注册、购物车、结算、订单、订单详情、个人信息、页面样式 | `626e331`、`d76af4f`、`30d4886`、`a865a02` |
| 店员 Swing | `OrderPanel`、`CustomerPanel` 及 `ApiClient` 协作 | `890aa37`、`dc13a5d` |
| 测试 | `AuthServiceTest`、`CustomerAuthServiceTest`、`CustomerServiceTest`、`CartWebControllerTest`、`OrderServiceTest`、拦截器与权限测试 | `42295da`、`037918a` |
| 文档/工程 | 测试计划、启动脚本、导入/未使用代码清理 | `4872566`、`7a5a68c`、`41fc4c8` |

对整体系统的理解：顾客下单只生成订单和缺书，不扣库存；店员到货增加库存，发货时才扣余额、扣库存并生成发货单。成员 B 负责顾客认证、交易服务、订单/发货接口和顾客 Web，与成员 A 的图书/库存/采购接口通过 `v_book_stock`、`sp_deduct_stock` 等边界衔接。

## 七、附件与证据（第十二节，成员 B 汇总）

| 附件 | 位置 |
|---|---|
| 源代码 | `server/`、`staff-client/` |
| DDL/迁移/回滚 | `db/01_schema.sql` ~ `db/07_rollback.sql`、`db/migrations/` |
| 交易脚本 | `db/04_procedures_trading.sql`、`db/05_triggers_trading.sql` |
| 测试数据 | `db/06_seed.sql` |
| 自动化测试结果 | `docs/evidence/自动化测试结果.md` |
| 手工联调记录 | `docs/evidence/手工联调记录.md` |
| 需求追踪 | `docs/需求追踪矩阵.md` |
| 架构/部署/时序图 | 本文第二节（可导出图片） |
| 性能/备份证据 | A 负责，见 `docs/性能测量记录.md`、`docs/备份恢复记录.md` |
| 运行说明 | `docs/开发与运行指南.md`、`scripts/README.md` |

### 待补截图

- 顾客端：图书列表、图书详情、登录、购物车、结算、订单详情、个人信息；
- 店员端：登录窗口、主窗口、订单/发货、客户/信用；
- 测试：`mvn test` 通过、401/403、库存不足/信用不足错误、`EXPLAIN ANALYZE`、异库恢复查询结果。

> 截图请使用最终 `v1.0` 代码和统一冻结数据，避免页面/数字与正文不一致。
