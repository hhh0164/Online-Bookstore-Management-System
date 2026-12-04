package com.example.bookstore.dao.supply;

import com.example.bookstore.support.PageHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ShortageDao {

    private final JdbcTemplate jdbcTemplate;

    public ShortageDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count(String status, Long bookId) {
        var q = filter(status, bookId);
        Long c = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM shortage_request sr WHERE 1=1 " + q.sql(),
                Long.class,
                q.args().toArray());
        return c == null ? 0 : c;
    }

    public List<Map<String, Object>> list(String status, Long bookId, int page, int size) {
        var q = filter(status, bookId);
        String sql =
                "SELECT sr.shortage_id AS shortageId, sr.book_id AS bookId, b.isbn, b.title, sr.source, "
                        + "sr.quantity, sr.request_date AS requestDate, sr.status, sr.customer_id AS customerId, "
                        + "c.name AS customerName, sr.note "
                        + "FROM shortage_request sr JOIN book b ON b.book_id = sr.book_id "
                        + "LEFT JOIN customer c ON c.customer_id = sr.customer_id "
                        + "WHERE 1=1 " + q.sql() + " ORDER BY sr.request_date DESC LIMIT ? OFFSET ?";
        List<Object> args = new ArrayList<>(q.args());
        args.add(size);
        args.add(PageHelper.offset(page, size));
        return jdbcTemplate.queryForList(sql, args.toArray());
    }

    public Optional<Map<String, Object>> findById(long shortageId) {
        var list = jdbcTemplate.queryForList(
                "SELECT sr.shortage_id AS shortageId, sr.book_id AS bookId, sr.status, sr.quantity, sr.purchase_order_id AS purchaseOrderId "
                        + "FROM shortage_request sr WHERE sr.shortage_id = ?",
                shortageId);
        return list.stream().findFirst();
    }

    private QueryParts filter(String status, Long bookId) {
        StringBuilder sql = new StringBuilder();
        List<Object> args = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append(" AND sr.status = ?");
            args.add(status);
        }
        if (bookId != null) {
            sql.append(" AND sr.book_id = ?");
            args.add(bookId);
        }
        return new QueryParts(sql.toString(), args);
    }

    private record QueryParts(String sql, List<Object> args) {
    }
}