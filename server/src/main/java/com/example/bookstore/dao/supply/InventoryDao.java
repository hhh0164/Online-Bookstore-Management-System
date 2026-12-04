package com.example.bookstore.dao.supply;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 供应链库存 DAO 原型（成员 A）。跨域接口读 v_book_stock，写操作走存储过程。
 */
@Repository
public class InventoryDao {

    private final JdbcTemplate jdbcTemplate;

    public InventoryDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count(boolean lowStockOnly) {
        if (lowStockOnly) {
            Long c = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM v_book_stock WHERE is_low_stock = 1", Long.class);
            return c == null ? 0 : c;
        }
        Long c = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM inventory", Long.class);
        return c == null ? 0 : c;
    }

    public List<Map<String, Object>> list(boolean lowStockOnly, int page, int size) {
        int offset = com.example.bookstore.support.PageHelper.offset(page, size);
        if (lowStockOnly) {
            return jdbcTemplate.queryForList(
                    "SELECT v.book_id AS bookId, v.isbn, v.title, v.stock_qty AS stockQty, "
                            + "v.safety_stock AS safetyStock, i.location, i.updated_at AS updatedAt "
                            + "FROM v_book_stock v JOIN inventory i ON i.book_id = v.book_id "
                            + "WHERE v.is_low_stock = 1 ORDER BY v.stock_qty LIMIT ? OFFSET ?",
                    size,
                    offset);
        }
        return jdbcTemplate.queryForList(
                "SELECT v.book_id AS bookId, v.isbn, v.title, v.stock_qty AS stockQty, "
                        + "v.safety_stock AS safetyStock, i.location, i.updated_at AS updatedAt "
                        + "FROM v_book_stock v JOIN inventory i ON i.book_id = v.book_id "
                        + "ORDER BY v.book_id LIMIT ? OFFSET ?",
                size,
                offset);
    }

    public Optional<Map<String, Object>> findByBookId(long bookId) {
        var list = jdbcTemplate.queryForList(
                "SELECT v.book_id AS bookId, v.isbn, v.title, v.stock_qty AS stockQty, "
                        + "v.safety_stock AS safetyStock, i.location, i.updated_at AS updatedAt "
                        + "FROM v_book_stock v JOIN inventory i ON i.book_id = v.book_id WHERE v.book_id = ?",
                bookId);
        return list.stream().findFirst();
    }

    public Map<String, Object> adjust(long bookId, int changeQty) {
        if (changeQty > 0) {
            addStock(bookId, changeQty);
        } else {
            deductStock(bookId, -changeQty);
        }
        return findByBookId(bookId).orElseThrow();
    }

    public void deductStock(long bookId, int qty) {
        jdbcTemplate.update("CALL sp_deduct_stock(?, ?)", bookId, qty);
    }

    public void addStock(long bookId, int qty) {
        jdbcTemplate.update("CALL sp_add_stock(?, ?)", bookId, qty);
    }

    public void scanLowStockShortages() {
        jdbcTemplate.update("CALL sp_generate_shortage_from_low_stock()");
    }
}