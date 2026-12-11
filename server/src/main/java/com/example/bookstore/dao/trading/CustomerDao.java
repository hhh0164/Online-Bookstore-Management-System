package com.example.bookstore.dao.trading;

import com.example.bookstore.support.PageHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class CustomerDao {

    private static final RowMapper<CustomerRow> MAPPER = (rs, i) -> new CustomerRow(
            rs.getLong("customer_id"),
            rs.getString("login_id"),
            rs.getString("password_hash"),
            rs.getString("name"),
            rs.getString("status"));

    private final JdbcTemplate jdbcTemplate;

    public CustomerDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<CustomerRow> findByLoginId(String loginId) {
        var list = jdbcTemplate.query(
                "SELECT customer_id, login_id, password_hash, name, status FROM customer WHERE login_id = ?",
                MAPPER,
                loginId);
        return list.stream().findFirst();
    }

    public long count(String keyword, Integer creditLevelId, String status) {
        var q = filter(keyword, creditLevelId, status);
        Long c = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM customer c WHERE 1=1 " + q.sql(), Long.class, q.args().toArray());
        return c == null ? 0 : c;
    }

    public List<Map<String, Object>> list(
            String keyword, Integer creditLevelId, String status, int page, int size) {
        var q = filter(keyword, creditLevelId, status);
        String sql =
                "SELECT c.customer_id AS customerId, c.login_id AS loginId, c.name, c.phone, c.email, "
                        + "c.balance, c.credit_level_id AS creditLevelId, cl.level_name AS creditLevelName, c.status "
                        + "FROM customer c JOIN credit_level cl ON cl.level_id = c.credit_level_id "
                        + "WHERE 1=1 " + q.sql() + " ORDER BY c.customer_id LIMIT ? OFFSET ?";
        List<Object> args = new ArrayList<>(q.args());
        args.add(size);
        args.add(PageHelper.offset(page, size));
        return jdbcTemplate.queryForList(sql, args.toArray());
    }

    public Optional<Map<String, Object>> findDetail(long customerId) {
        var list = jdbcTemplate.queryForList(
                "SELECT c.customer_id AS customerId, c.login_id AS loginId, c.name, c.phone, c.email, c.address, "
                        + "c.balance, c.credit_level_id AS creditLevelId, cl.level_name AS creditLevelName, c.status "
                        + "FROM customer c JOIN credit_level cl ON cl.level_id = c.credit_level_id "
                        + "WHERE c.customer_id = ?",
                customerId);
        return list.stream().findFirst();
    }

    public long countTransactions(long customerId) {
        Long c = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM account_transaction WHERE customer_id = ?", Long.class, customerId);
        return c == null ? 0 : c;
    }

    public List<Map<String, Object>> listTransactions(long customerId, int page, int size) {
        return jdbcTemplate.queryForList(
                "SELECT txn_id AS txnId, txn_type AS txnType, amount, balance_after AS balanceAfter, "
                        + "txn_time AS txnTime, note FROM account_transaction WHERE customer_id = ? "
                        + "ORDER BY txn_time DESC LIMIT ? OFFSET ?",
                customerId,
                size,
                PageHelper.offset(page, size));
    }

    public List<Map<String, Object>> listCreditLevels() {
        return jdbcTemplate.queryForList(
                "SELECT level_id AS levelId, level_name AS levelName, "
                        + "discount_rate AS discountRate, can_overdraft AS canOverdraft, "
                        + "overdraft_limit AS overdraftLimit, description "
                        + "FROM credit_level ORDER BY level_id");
    }

    public Optional<Map<String, Object>> findCreditLevel(int levelId) {
        var list = jdbcTemplate.queryForList(
                "SELECT level_id AS levelId, level_name AS levelName, "
                        + "discount_rate AS discountRate, can_overdraft AS canOverdraft, "
                        + "overdraft_limit AS overdraftLimit, description "
                        + "FROM credit_level WHERE level_id = ?",
                levelId);
        return list.stream().findFirst();
    }

    public void updateCreditLevel(long customerId, int creditLevelId) {
        jdbcTemplate.update(
                "UPDATE customer SET credit_level_id = ? WHERE customer_id = ?",
                creditLevelId,
                customerId);
    }

    public void updateProfile(
            long customerId, String name, String address, String phone, String email) {
        jdbcTemplate.update(
                "UPDATE customer SET name = ?, address = ?, phone = ?, email = ? "
                        + "WHERE customer_id = ?",
                name, address, phone, email, customerId);
    }

    public long insert(
            String loginId,
            String passwordHash,
            String name,
            String address,
            String phone,
            String email) {
        var kh = new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbcTemplate.update(
                con -> {
                    var ps = con.prepareStatement(
                            "INSERT INTO customer (login_id, password_hash, name, address, phone, email) "
                                    + "VALUES (?,?,?,?,?,?)",
                            java.sql.Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, loginId);
                    ps.setString(2, passwordHash);
                    ps.setString(3, name);
                    ps.setString(4, address);
                    ps.setString(5, phone);
                    ps.setString(6, email);
                    return ps;
                },
                kh);
        return kh.getKey().longValue();
    }

    private QueryParts filter(String keyword, Integer creditLevelId, String status) {
        StringBuilder sql = new StringBuilder();
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (c.name LIKE ? OR c.login_id LIKE ? OR c.phone LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (creditLevelId != null) {
            sql.append(" AND c.credit_level_id = ?");
            args.add(creditLevelId);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND c.status = ?");
            args.add(status);
        }
        return new QueryParts(sql.toString(), args);
    }

    private record QueryParts(String sql, List<Object> args) {
    }

    public record CustomerRow(
            long customerId, String loginId, String passwordHash, String name, String status) {
    }
}