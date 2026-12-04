package com.example.bookstore.dao.supply;

import com.example.bookstore.support.PageHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class SupplierDao {

    private final JdbcTemplate jdbcTemplate;

    public SupplierDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count(String keyword, String status) {
        var q = filter(keyword, status);
        Long c = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM supplier s WHERE 1=1 " + q.sql(), Long.class, q.args().toArray());
        return c == null ? 0 : c;
    }

    public List<Map<String, Object>> list(String keyword, String status, int page, int size) {
        var q = filter(keyword, status);
        String sql = "SELECT supplier_id AS supplierId, name, contact_name AS contactName, phone, email, address, status "
                + "FROM supplier s WHERE 1=1 " + q.sql() + " ORDER BY supplier_id LIMIT ? OFFSET ?";
        List<Object> args = new ArrayList<>(q.args());
        args.add(size);
        args.add(PageHelper.offset(page, size));
        return jdbcTemplate.queryForList(sql, args.toArray());
    }

    public Optional<Map<String, Object>> findById(long supplierId) {
        var list = jdbcTemplate.queryForList(
                "SELECT supplier_id AS supplierId, name, contact_name AS contactName, phone, email, address, status "
                        + "FROM supplier WHERE supplier_id = ?",
                supplierId);
        return list.stream().findFirst();
    }

    public long insert(String name, String contactName, String phone, String email, String address, String status) {
        var kh = new GeneratedKeyHolder();
        jdbcTemplate.update(
                con -> {
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO supplier (name, contact_name, phone, email, address, status) VALUES (?,?,?,?,?,?)",
                            Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, name);
                    ps.setString(2, contactName);
                    ps.setString(3, phone);
                    ps.setString(4, email);
                    ps.setString(5, address);
                    ps.setString(6, status);
                    return ps;
                },
                kh);
        return kh.getKey().longValue();
    }

    public void update(
            long supplierId,
            String name,
            String contactName,
            String phone,
            String email,
            String address,
            String status) {
        jdbcTemplate.update(
                "UPDATE supplier SET name=?, contact_name=?, phone=?, email=?, address=?, status=? WHERE supplier_id=?",
                name,
                contactName,
                phone,
                email,
                address,
                status,
                supplierId);
    }

    public void deactivate(long supplierId) {
        jdbcTemplate.update("UPDATE supplier SET status = 'INACTIVE' WHERE supplier_id = ?", supplierId);
    }

    public List<Map<String, Object>> listSupplierBooks(long supplierId) {
        return jdbcTemplate.queryForList(
                "SELECT sb.book_id AS bookId, b.isbn, b.title, sb.supply_price AS supplyPrice, "
                        + "sb.lead_time_days AS leadTimeDays, sb.min_order_qty AS minOrderQty, sb.available "
                        + "FROM supplier_book sb JOIN book b ON b.book_id = sb.book_id WHERE sb.supplier_id = ?",
                supplierId);
    }

    public void upsertSupplierBook(
            long supplierId,
            long bookId,
            BigDecimal supplyPrice,
            int leadTimeDays,
            int minOrderQty,
            boolean available) {
        jdbcTemplate.update(
                "INSERT INTO supplier_book (supplier_id, book_id, supply_price, lead_time_days, min_order_qty, available) "
                        + "VALUES (?,?,?,?,?,?) ON DUPLICATE KEY UPDATE supply_price=VALUES(supply_price), "
                        + "lead_time_days=VALUES(lead_time_days), min_order_qty=VALUES(min_order_qty), available=VALUES(available)",
                supplierId,
                bookId,
                supplyPrice,
                leadTimeDays,
                minOrderQty,
                available ? 1 : 0);
    }

    public void deleteSupplierBook(long supplierId, long bookId) {
        jdbcTemplate.update("DELETE FROM supplier_book WHERE supplier_id = ? AND book_id = ?", supplierId, bookId);
    }

    public Optional<BigDecimal> findSupplyPrice(long supplierId, long bookId) {
        var list = jdbcTemplate.queryForList(
                "SELECT supply_price FROM supplier_book WHERE supplier_id = ? AND book_id = ? AND available = 1",
                supplierId,
                bookId);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of((BigDecimal) list.getFirst().get("supply_price"));
    }

    private QueryParts filter(String keyword, String status) {
        StringBuilder sql = new StringBuilder();
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND s.name LIKE ?");
            args.add("%" + keyword.trim() + "%");
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND s.status = ?");
            args.add(status);
        }
        return new QueryParts(sql.toString(), args);
    }

    private record QueryParts(String sql, List<Object> args) {
    }
}