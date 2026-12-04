package com.example.bookstore.support;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;

@Component
public class ProcedureSupport {

    private final JdbcTemplate jdbcTemplate;

    public ProcedureSupport(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long registerShortage(
            long bookId, Long customerId, String source, int quantity, String note) {
        return jdbcTemplate.execute(
                (Connection con) -> {
                    try (CallableStatement cs = con.prepareCall(
                            "{CALL sp_register_shortage(?, ?, ?, ?, ?, ?)}")) {
                        cs.setLong(1, bookId);
                        if (customerId == null) {
                            cs.setNull(2, Types.BIGINT);
                        } else {
                            cs.setLong(2, customerId);
                        }
                        cs.setString(3, source);
                        cs.setInt(4, quantity);
                        cs.setString(5, note);
                        cs.registerOutParameter(6, Types.BIGINT);
                        cs.execute();
                        return cs.getLong(6);
                    }
                });
    }

    public void createPurchaseOrder(
            long supplierId,
            java.time.LocalDate expectedDate,
            String note,
            String itemsJson,
            java.util.function.LongConsumer poIdConsumer) {
        jdbcTemplate.execute((Connection con) -> {
            try (CallableStatement cs = con.prepareCall(
                    "{CALL sp_create_purchase_order(?, ?, ?, ?, ?)}")) {
                cs.setLong(1, supplierId);
                if (expectedDate == null) {
                    cs.setNull(2, Types.DATE);
                } else {
                    cs.setDate(2, java.sql.Date.valueOf(expectedDate));
                }
                cs.setString(3, note);
                cs.setString(4, itemsJson);
                cs.registerOutParameter(5, Types.BIGINT);
                cs.execute();
                poIdConsumer.accept(cs.getLong(5));
            }
            return null;
        });
    }

    public long receivePurchase(long poId, String itemsJson) {
        return jdbcTemplate.execute((Connection con) -> {
            try (CallableStatement cs = con.prepareCall("{CALL sp_receive_purchase(?, ?, ?)}")) {
                cs.setLong(1, poId);
                cs.setString(2, itemsJson);
                cs.registerOutParameter(3, Types.BIGINT);
                cs.execute();
                return cs.getLong(3);
            }
        });
    }

    public long placeOrder(
            long customerId,
            String shipAddress,
            String contactName,
            String contactPhone,
            String itemsJson) {
        return jdbcTemplate.execute((Connection con) -> {
            try (CallableStatement cs = con.prepareCall(
                    "{CALL sp_place_order(?, ?, ?, ?, ?, ?)}")) {
                cs.setLong(1, customerId);
                cs.setString(2, shipAddress);
                cs.setString(3, contactName);
                cs.setString(4, contactPhone);
                cs.setString(5, itemsJson);
                cs.registerOutParameter(6, Types.BIGINT);
                cs.execute();
                return cs.getLong(6);
            }
        });
    }

    public long shipOrder(long orderId, Long operatorStaffId, String carrier, String trackingNo) {
        return jdbcTemplate.execute((Connection con) -> {
            try (CallableStatement cs = con.prepareCall(
                    "{CALL sp_ship_order(?, ?, ?, ?, ?)}")) {
                cs.setLong(1, orderId);
                if (operatorStaffId == null) {
                    cs.setNull(2, Types.BIGINT);
                } else {
                    cs.setLong(2, operatorStaffId);
                }
                cs.setString(3, carrier);
                cs.setString(4, trackingNo);
                cs.registerOutParameter(5, Types.BIGINT);
                cs.execute();
                return cs.getLong(5);
            }
        });
    }

    public void cancelOrder(long orderId) {
        jdbcTemplate.update("CALL sp_cancel_order(?)", orderId);
    }

    public void recharge(long customerId, java.math.BigDecimal amount, Long operatorStaffId, String note) {
        jdbcTemplate.update(
                "CALL sp_recharge(?, ?, ?, ?)",
                customerId,
                amount,
                operatorStaffId,
                note);
    }
}