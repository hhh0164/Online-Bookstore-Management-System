package com.example.bookstore.service.trading;

import com.example.bookstore.common.PageData;
import com.example.bookstore.dao.trading.CustomerDao;
import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.support.PageHelper;
import com.example.bookstore.support.ProcedureSupport;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class CustomerService {

    private final CustomerDao customerDao;
    private final ProcedureSupport procedures;
    private final JdbcTemplate jdbcTemplate;

    public CustomerService(CustomerDao customerDao, ProcedureSupport procedures, JdbcTemplate jdbcTemplate) {
        this.customerDao = customerDao;
        this.procedures = procedures;
        this.jdbcTemplate = jdbcTemplate;
    }

    public PageData<Map<String, Object>> list(
            String keyword, Integer creditLevelId, String status, Integer page, Integer size) {
        int p = PageHelper.clampPage(page);
        int s = PageHelper.clampSize(size);
        long total = customerDao.count(keyword, creditLevelId, status);
        return new PageData<>(customerDao.list(keyword, creditLevelId, status, p, s), total, p, s);
    }

    public Map<String, Object> get(long id) {
        return customerDao.findDetail(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "客户不存在"));
    }

    public PageData<Map<String, Object>> transactions(long customerId, Integer page, Integer size) {
        int p = PageHelper.clampPage(page);
        int s = PageHelper.clampSize(size);
        long total = customerDao.countTransactions(customerId);
        return new PageData<>(customerDao.listTransactions(customerId, p, s), total, p, s);
    }

    public List<Map<String, Object>> creditLevels() {
        return customerDao.listCreditLevels();
    }

    @Transactional
    public Map<String, Object> changeCreditLevel(long customerId, int creditLevelId) {
        get(customerId);
        customerDao.findCreditLevel(creditLevelId)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "信用等级不存在"));
        customerDao.updateCreditLevel(customerId, creditLevelId);
        return get(customerId);
    }

    @Transactional
    public Map<String, Object> updateProfile(
            long customerId, String name, String address, String phone, String email) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("VALIDATION_ERROR", "姓名不能为空");
        }
        get(customerId);
        customerDao.updateProfile(customerId, name.trim(), address, phone, email);
        return get(customerId);
    }

    @Transactional
    public Map<String, Object> recharge(
            long customerId, BigDecimal amount, Long operatorStaffId, String note) {
        if (amount == null || amount.signum() <= 0) {
            throw new BusinessException("BAD_REQUEST", "充值金额必须大于 0");
        }
        get(customerId);
        procedures.recharge(customerId, amount, operatorStaffId, note);
        Long txnId = jdbcTemplate.queryForObject(
                "SELECT MAX(txn_id) FROM account_transaction WHERE customer_id = ?",
                Long.class,
                customerId);
        BigDecimal balance = jdbcTemplate.queryForObject(
                "SELECT balance FROM customer WHERE customer_id = ?", BigDecimal.class, customerId);
        return Map.of("customerId", customerId, "balance", balance, "txnId", txnId == null ? 0L : txnId);
    }
}