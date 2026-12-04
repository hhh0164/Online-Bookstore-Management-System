package com.example.bookstore.jdbc;

import java.sql.CallableStatement;
import java.sql.Connection;

/**
 * 实验 16：事务演示 — 扣减库存失败时回滚（调用 sp_deduct_stock）。
 */
public final class JdbcStockTransactionDemo {

    public static void main(String[] args) throws Exception {
        long bookId = args.length > 0 ? Long.parseLong(args[0]) : 1L;
        int qty = args.length > 1 ? Integer.parseInt(args[1]) : 99999;

        try (Connection conn = JdbcConnectionFactory.open()) {
            conn.setAutoCommit(false);
            try (CallableStatement cs = conn.prepareCall("{CALL sp_deduct_stock(?, ?)}")) {
                cs.setLong(1, bookId);
                cs.setInt(2, qty);
                cs.execute();
                conn.commit();
                System.out.println("Deducted " + qty + " for book " + bookId);
            } catch (Exception ex) {
                conn.rollback();
                System.out.println("Rolled back: " + ex.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}