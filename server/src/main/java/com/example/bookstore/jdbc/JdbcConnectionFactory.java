package com.example.bookstore.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 实验 16 原生 JDBC 连接工厂（成员 A · 刘经纬）。
 * 口令仅从环境变量或 JVM 参数读取，不写死在仓库中。
 */
public final class JdbcConnectionFactory {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/bookstore?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8";

    private JdbcConnectionFactory() {
    }

    public static Connection open() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String url = env("BOOKSTORE_JDBC_URL", DEFAULT_URL);
        String user = env("BOOKSTORE_DB_USER", "bookstore_app");
        String password = env("BOOKSTORE_DB_PASSWORD", "");
        if (password.isEmpty()) {
            throw new IllegalStateException(
                    "Set BOOKSTORE_DB_PASSWORD or -DBOOKSTORE_DB_PASSWORD=... before running JDBC demos");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String env(String key, String defaultValue) {
        String v = System.getenv(key);
        if (v != null && !v.isBlank()) {
            return v;
        }
        return System.getProperty(key, defaultValue);
    }
}