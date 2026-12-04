package com.example.bookstore.service.supply;

import com.example.bookstore.common.PageData;
import com.example.bookstore.dao.supply.PurchaseOrderDao;
import com.example.bookstore.dao.supply.ShortageDao;
import com.example.bookstore.dao.supply.SupplierDao;
import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.support.PageHelper;
import com.example.bookstore.support.ProcedureSupport;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ShortageService {

    private final ShortageDao shortageDao;
    private final SupplierDao supplierDao;
    private final ProcedureSupport procedures;
    private final PurchaseOrderDao purchaseOrderDao;
    private final ObjectMapper objectMapper;

    public ShortageService(
            ShortageDao shortageDao,
            SupplierDao supplierDao,
            ProcedureSupport procedures,
            PurchaseOrderDao purchaseOrderDao,
            ObjectMapper objectMapper) {
        this.shortageDao = shortageDao;
        this.supplierDao = supplierDao;
        this.procedures = procedures;
        this.purchaseOrderDao = purchaseOrderDao;
        this.objectMapper = objectMapper;
    }

    public PageData<Map<String, Object>> list(String status, Long bookId, Integer page, Integer size) {
        int p = PageHelper.clampPage(page);
        int s = PageHelper.clampSize(size);
        long total = shortageDao.count(status, bookId);
        return new PageData<>(shortageDao.list(status, bookId, p, s), total, p, s);
    }

    @Transactional
    public Map<String, Object> register(RegisterRequest req) {
        long id = procedures.registerShortage(
                req.bookId(), req.customerId(), req.source(), req.quantity(), req.note());
        return Map.of("shortageId", id);
    }

    @Transactional
    public Map<String, Object> createPurchaseFromShortage(long shortageId, PurchaseFromShortageRequest req) {
        var row = shortageDao.findById(shortageId)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "缺书不存在"));
        if (!"OPEN".equals(row.get("status"))) {
            throw new BusinessException("BAD_REQUEST", "缺书状态不是 OPEN");
        }
        long bookId = ((Number) row.get("bookId")).longValue();
        int quantity = ((Number) row.get("quantity")).intValue();
        BigDecimal price = req.unitPrice();
        if (price == null) {
            price = supplierDao.findSupplyPrice(req.supplierId(), bookId)
                    .orElseThrow(() -> new BusinessException(
                            ErrorCode.BAD_REQUEST, "未找到供货价格，请指定 unitPrice", HttpStatus.BAD_REQUEST));
        }
        var item = new LinkedHashMap<String, Object>();
        item.put("book_id", bookId);
        item.put("quantity", quantity);
        item.put("unit_price", price);
        item.put("shortage_id", shortageId);
        String json = toJson(List.of(item));
        AtomicLong poId = new AtomicLong();
        procedures.createPurchaseOrder(req.supplierId(), req.expectedDate(), req.note(), json, poId::set);
        return Map.of("poId", poId.get(), "poNo", purchaseOrderDao.findPoNo(poId.get()));
    }

    private String toJson(Object o) {
        try {
            return objectMapper.writeValueAsString(o);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    public record RegisterRequest(
            long bookId, int quantity, String source, Long customerId, String note) {
    }

    public record PurchaseFromShortageRequest(
            long supplierId, BigDecimal unitPrice, LocalDate expectedDate, String note) {
    }
}