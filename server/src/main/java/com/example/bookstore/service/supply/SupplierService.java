package com.example.bookstore.service.supply;

import com.example.bookstore.common.PageData;
import com.example.bookstore.dao.supply.SupplierDao;
import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.support.PageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class SupplierService {

    private final SupplierDao supplierDao;

    public SupplierService(SupplierDao supplierDao) {
        this.supplierDao = supplierDao;
    }

    public PageData<Map<String, Object>> list(String keyword, String status, Integer page, Integer size) {
        int p = PageHelper.clampPage(page);
        int s = PageHelper.clampSize(size);
        long total = supplierDao.count(keyword, status);
        return new PageData<>(supplierDao.list(keyword, status, p, s), total, p, s);
    }

    public Map<String, Object> get(long id) {
        return supplierDao.findById(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "供应商不存在"));
    }

    @Transactional
    public long create(SupplierRequest req) {
        return supplierDao.insert(
                req.name(), req.contactName(), req.phone(), req.email(), req.address(),
                req.status() == null ? "ACTIVE" : req.status());
    }

    @Transactional
    public void update(long id, SupplierRequest req) {
        supplierDao.update(
                id, req.name(), req.contactName(), req.phone(), req.email(), req.address(), req.status());
    }

    @Transactional
    public void deactivate(long id) {
        supplierDao.deactivate(id);
    }

    public List<Map<String, Object>> listBooks(long supplierId) {
        return supplierDao.listSupplierBooks(supplierId);
    }

    @Transactional
    public void upsertBook(long supplierId, long bookId, SupplierBookRequest req) {
        supplierDao.upsertSupplierBook(
                supplierId,
                bookId,
                req.supplyPrice(),
                req.leadTimeDays(),
                req.minOrderQty(),
                req.available());
    }

    @Transactional
    public void deleteBook(long supplierId, long bookId) {
        supplierDao.deleteSupplierBook(supplierId, bookId);
    }

    public record SupplierRequest(
            String name,
            String contactName,
            String phone,
            String email,
            String address,
            String status) {
    }

    public record SupplierBookRequest(
            BigDecimal supplyPrice, int leadTimeDays, int minOrderQty, boolean available) {
    }
}