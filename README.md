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
- [开发规范](docs/开发规范.md)
- [环境搭建与运行](docs/环境搭建与运行.md)
- [技术栈选型](docs/技术栈选型.md)
- [应用架构方案](docs/应用架构方案.md)
- [项目协作约定（CLAUDE.md）](CLAUDE.md)
- [课程设计指导书](<docs/数据库系统原理课程设计指导书删减版 .doc>)
- [综合实验报告模板](docs/综合实验报告模板.docx)

快速开始：先按 [环境搭建与运行](docs/环境搭建与运行.md) 建库、启动后端和店员客户端。
