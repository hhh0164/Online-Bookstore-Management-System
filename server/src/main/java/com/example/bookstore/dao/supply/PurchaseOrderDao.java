package com.example.bookstore.dao.supply;

import com.example.bookstore.support.PageHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class PurchaseOrderDao {

    private final JdbcTemplate jdbcTemplate;

    public PurchaseOrderDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count(String status, Long supplierId, LocalDate from, LocalDate to) {
        var q = filter(status, supplierId, from, to);
        Long c = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM purchase_order po WHERE 1=1 " + q.sql(), Long.class, q.args().toArray());
        return c == null ? 0 : c;
    }

    public List<Map<String, Object>> list(
            String status, Long supplierId, LocalDate from, LocalDate to, int page, int size) {
        var q = filter(status, supplierId, from, to);
        String sql =
                "SELECT po.po_id AS poId, po.po_no AS poNo, po.supplier_id AS supplierId, sup.name AS supplierName, "
                        + "po.order_date AS orderDate, po.expected_date AS expectedDate, po.status, po.total_amount AS totalAmount "
                        + "FROM purchase_order po JOIN supplier sup ON sup.supplier_id = po.supplier_id "
                        + "WHERE 1=1 " + q.sql() + " ORDER BY po.order_date DESC LIMIT ? OFFSET ?";
        List<Object> args = new ArrayList<>(q.args());
        args.add(size);
        args.add(PageHelper.offset(page, size));
        return jdbcTemplate.queryForList(sql, args.toArray());
    }

    public Optional<Map<String, Object>> findHeader(long poId) {
        var list = jdbcTemplate.queryForList(
                "SELECT po.po_id AS poId, po.po_no AS poNo, po.supplier_id AS supplierId, sup.name AS supplierName, "
                        + "po.order_date AS orderDate, po.expected_date AS expectedDate, po.status, po.total_amount AS totalAmount, po.note "
                        + "FROM purchase_order po JOIN supplier sup ON sup.supplier_id = po.supplier_id WHERE po.po_id = ?",
                poId);
        return list.stream().findFirst();
    }

    public List<Map<String, Object>> findItems(long poId) {
        return jdbcTemplate.queryForList(
                "SELECT poi.po_item_id AS poItemId, poi.book_id AS bookId, b.isbn, b.title, "
                        + "poi.quantity, poi.unit_price AS unitPrice, poi.received_qty AS receivedQty, poi.amount "
                        + "FROM purchase_order_item poi JOIN book b ON b.book_id = poi.book_id WHERE poi.po_id = ?",
                poId);
    }

    public String findPoNo(long poId) {
        return jdbcTemplate.queryForObject("SELECT po_no FROM purchase_order WHERE po_id = ?", String.class, poId);
    }

    public String findReceiptNo(long receiptId) {
        return jdbcTemplate.queryForObject(
                "SELECT receipt_no FROM purchase_receipt WHERE receipt_id = ?", String.class, receiptId);
    }

    public String findPoStatus(long poId) {
        return jdbcTemplate.queryForObject("SELECT status FROM purchase_order WHERE po_id = ?", String.class, poId);
    }

    private QueryParts filter(String status, Long supplierId, LocalDate from, LocalDate to) {
        StringBuilder sql = new StringBuilder();
        List<Object> args = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append(" AND po.status = ?");
            args.add(status);
        }
        if (supplierId != null) {
            sql.append(" AND po.supplier_id = ?");
            args.add(supplierId);
        }
        if (from != null) {
            sql.append(" AND DATE(po.order_date) >= ?");
            args.add(from);
        }
        if (to != null) {
            sql.append(" AND DATE(po.order_date) <= ?");
            args.add(to);
        }
        return new QueryParts(sql.toString(), args);
    }

    private record QueryParts(String sql, List<Object> args) {
    }
}