package com.example.bookstore.dao.trading;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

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

    public record CustomerRow(
            long customerId, String loginId, String passwordHash, String name, String status) {
    }
}