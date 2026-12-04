package com.example.bookstore.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 实验 16：加载驱动、连接、参数化查询、关闭资源（成员 A）。
 * 运行：{@code mvn -pl server exec:java -Dexec.mainClass=com.example.bookstore.jdbc.JdbcRawDemo}
 */
public final class JdbcRawDemo {

    public static void main(String[] args) throws Exception {
        String keyword = args.length > 0 ? args[0] : "数据库";
        try (Connection conn = JdbcConnectionFactory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT b.book_id, b.isbn, b.title, b.price, IFNULL(i.stock_qty, 0) AS stock_qty "
                             + "FROM book b LEFT JOIN inventory i ON i.book_id = b.book_id "
                             + "WHERE b.title LIKE ? ORDER BY b.book_id")) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("title LIKE %" + keyword + "%");
                while (rs.next()) {
                    System.out.printf(
                            "%d\t%s\t%s\t%.2f\tstock=%d%n",
                            rs.getLong("book_id"),
                            rs.getString("isbn"),
                            rs.getString("title"),
                            rs.getBigDecimal("price"),
                            rs.getInt("stock_qty"));
                }
            }
        }
    }
}