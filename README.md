# 网上书店管理系统

数据库系统原理课程设计，对应实验 15（数据库设计）、实验 16（数据库应用开发）、实验 17（综合实验）。

## 技术路线

- 后端：Java 21 + Spring Boot 3.5.16 + Spring MVC + Spring JDBC（`JdbcTemplate`）
- 数据库：MySQL 8.0，使用视图、存储过程、触发器
- 店员端：Java Swing 桌面客户端（C/S），通过 `/api/**` 调用后端
- 顾客端：Thymeleaf + Bootstrap（B/S），通过 `/web/**` 访问
- 认证：Session + `HandlerInterceptor` + BCrypt
- 构建：Maven 多模块（`server` + `staff-client`）

## 项目结构

```text
bookstore-parent/
  pom.xml
  server/          # Spring Boot 中间层 + 顾客 Thymeleaf
  staff-client/    # Swing 店员客户端
  db/              # 01_schema.sql … 07_rollback.sql（M1 补齐）
  docs/            # 设计、接口、分工、运行文档
```

## 快速开始

```bash
mvn clean package
java -jar server/target/bookstore-server-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
java -jar staff-client/target/staff-client.jar
```

顾客端：`http://localhost:8080/web/books`。建库、配置和常见问题见 [开发与运行指南](docs/开发与运行指南.md)。

## 文档

- [团队分工方案](docs/团队分工方案.md)
- [数据库设计](docs/数据库设计.md)
- [接口约定](docs/接口约定.md)
- [技术方案（架构与技术栈）](docs/技术方案.md)
- [开发与运行指南](docs/开发与运行指南.md)
- [项目协作约定（CLAUDE.md）](CLAUDE.md)
- [课程设计指导书](<docs/数据库系统原理课程设计指导书删减版 .doc>)
- [综合实验报告模板](docs/综合实验报告模板.docx)

快速开始：先按 [开发与运行指南](docs/开发与运行指南.md) 建库、启动后端和店员客户端。
