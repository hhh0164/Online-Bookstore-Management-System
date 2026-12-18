# 启动脚本

Windows 一键启动脚本，自动检查 Java/Maven/MySQL、构建 jar、启动 Spring Boot 后端和 Swing 店员端。

## 前置条件

- JDK 21 或 25，`java` 在 PATH 中
- Maven 3.9+，`mvn` 在 PATH 中
- MySQL 8.0 正在运行，监听 3306
- `server/src/main/resources/application-local.yml` 已填写本地数据库口令（该文件已被 `.gitignore` 忽略）
- 数据库已执行 `db/README.md` 中的建表/种子脚本

## 使用

在仓库根目录执行：

```bat
start-bookstore.bat
```

| 命令 | 说明 |
|---|---|
| `start-bookstore.bat` | 构建缺失的 jar 后启动后端和店员端 |
| `start-bookstore.bat -Build` | 强制 `mvn -DskipTests package` 后启动 |
| `start-bookstore.bat -NoClient` | 只启动后端，不打开 Swing |
| `start-bookstore.bat -OpenBrowser` | 启动后打开顾客页面 |
| `start-bookstore.bat -Port 8081` | 指定后端端口 |
| `start-bookstore.bat -Stop` | 停止脚本启动的后端/店员端 |
| `stop-bookstore.bat` | 等同于 `-Stop` |

## 运行文件

- PID：`.run/server.pid`、`.run/client.pid`
- 日志：`.run/server.out.log`、`.run/server.err.log`、`.run/client.out.log`、`.run/client.err.log`
- `.run/` 已被 `.gitignore` 忽略

脚本只停止自己记录 PID 的进程，不会按进程名误杀其他 Java 程序。

## 顾客端

后端启动后访问：

```text
http://localhost:8080/web/books
```

店员端由脚本启动；如需手动运行，见根目录 [README](../../../README.md)。
