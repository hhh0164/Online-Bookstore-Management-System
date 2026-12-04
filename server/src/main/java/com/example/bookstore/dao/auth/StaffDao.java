package com.example.bookstore.dao.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class StaffDao {

    private static final RowMapper<StaffRow> MAPPER = (rs, i) -> new StaffRow(
            rs.getLong("staff_id"),
            rs.getString("login_id"),
            rs.getString("password_hash"),
            rs.getString("name"),
            rs.getString("role"));

    private final JdbcTemplate jdbcTemplate;

    public StaffDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<StaffRow> findByLoginId(String loginId) {
        var list = jdbcTemplate.query(
                "SELECT staff_id, login_id, password_hash, name, role FROM staff WHERE login_id = ? AND status = 1",
                MAPPER,
                loginId);
        return list.stream().findFirst();
    }

    public Optional<StaffRow> findById(long staffId) {
        var list = jdbcTemplate.query(
                "SELECT staff_id, login_id, password_hash, name, role FROM staff WHERE staff_id = ? AND status = 1",
                MAPPER,
                staffId);
        return list.stream().findFirst();
    }

    public record StaffRow(long staffId, String loginId, String passwordHash, String name, String role) {
    }
}