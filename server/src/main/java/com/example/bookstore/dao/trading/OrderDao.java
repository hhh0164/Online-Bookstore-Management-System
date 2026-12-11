package com.example.bookstore.dao.trading;

import com.example.bookstore.support.PageHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class OrderDao {

    private final JdbcTemplate jdbcTemplate;

    public OrderDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count(String status, String paymentStatus, Long customerId, LocalDate from, LocalDate to) {
        var q = filter(status, paymentStatus, customerId, from, to);
        Long c = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders o WHERE 1=1 " + q.sql(), Long.class, q.args().toArray());
        return c == null ? 0 : c;
    }

    public List<Map<String, Object>> list(
            String status, String paymentStatus, Long customerId, LocalDate from, LocalDate to, int page, int size) {
        var q = filter(status, paymentStatus, customerId, from, to);
        String sql =
                "SELECT o.order_id AS orderId, o.order_no AS orderNo, o.customer_id AS customerId, "
                        + "c.name AS customerName, o.order_date AS orderDate, o.status, o.payment_status AS paymentStatus, "
                        + "o.total_amount AS totalAmount, o.discount_amount AS discountAmount, o.payable_amount AS payableAmount "
                        + "FROM orders o JOIN customer c ON c.customer_id = o.customer_id "
                        + "WHERE 1=1 " + q.sql() + " ORDER BY o.order_date DESC LIMIT ? OFFSET ?";
        List<Object> args = new ArrayList<>(q.args());
        args.add(size);
        args.add(PageHelper.offset(page, size));
        return jdbcTemplate.queryForList(sql, args.toArray());
    }

    public Optional<Map<String, Object>> findHeader(long orderId) {
        var list = jdbcTemplate.queryForList(
                "SELECT o.order_id AS orderId, o.order_no AS orderNo, o.customer_id AS customerId, c.name AS customerName, "
                        + "o.order_date AS orderDate, o.status, o.payment_status AS paymentStatus, "
                        + "o.total_amount AS totalAmount, o.discount_amount AS discountAmount, o.payable_amount AS payableAmount, "
                        + "o.ship_address AS shipAddress, o.contact_name AS contactName, o.contact_phone AS contactPhone "
                        + "FROM orders o JOIN customer c ON c.customer_id = o.customer_id WHERE o.order_id = ?",
                orderId);
        return list.stream().findFirst();
    }

    public List<Map<String, Object>> findItems(long orderId) {
        return jdbcTemplate.queryForList(
                "SELECT oi.order_item_id AS orderItemId, oi.book_id AS bookId, b.isbn, b.title, "
                        + "oi.quantity, oi.unit_price AS unitPrice, oi.discount_rate AS discountRate, oi.amount, oi.shipped_qty AS shippedQty "
                        + "FROM order_item oi JOIN book b ON b.book_id = oi.book_id WHERE oi.order_id = ?",
                orderId);
    }

    public List<Map<String, Object>> findShipments(long orderId) {
        return jdbcTemplate.queryForList(
                "SELECT shipment_id AS shipmentId, shipment_no AS shipmentNo, "
                        + "ship_date AS shipDate, carrier, tracking_no AS trackingNo, status "
                        + "FROM shipment WHERE order_id = ? ORDER BY shipment_id",
                orderId);
    }

    public List<Map<String, Object>> listByCustomer(long customerId, int page, int size) {
        return list(null, null, customerId, null, null, page, size);
    }

    private QueryParts filter(
            String status, String paymentStatus, Long customerId, LocalDate from, LocalDate to) {
        StringBuilder sql = new StringBuilder();
        List<Object> args = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append(" AND o.status = ?");
            args.add(status);
        }
        if (paymentStatus != null && !paymentStatus.isBlank()) {
            sql.append(" AND o.payment_status = ?");
            args.add(paymentStatus);
        }
        if (customerId != null) {
            sql.append(" AND o.customer_id = ?");
            args.add(customerId);
        }
        if (from != null) {
            sql.append(" AND DATE(o.order_date) >= ?");
            args.add(from);
        }
        if (to != null) {
            sql.append(" AND DATE(o.order_date) <= ?");
            args.add(to);
        }
        return new QueryParts(sql.toString(), args);
    }

    private record QueryParts(String sql, List<Object> args) {
    }
}