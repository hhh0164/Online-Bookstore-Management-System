package com.example.bookstore.service.supply;

import com.example.bookstore.common.PageData;
import com.example.bookstore.dao.supply.PurchaseOrderDao;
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
public class PurchaseOrderService {

    private final PurchaseOrderDao purchaseOrderDao;
    private final ProcedureSupport procedures;
    private final ObjectMapper objectMapper;

    public PurchaseOrderService(
            PurchaseOrderDao purchaseOrderDao, ProcedureSupport procedures, ObjectMapper objectMapper) {
        this.purchaseOrderDao = purchaseOrderDao;
        this.procedures = procedures;
        this.objectMapper = objectMapper;
    }

    public PageData<Map<String, Object>> list(
            String status, Long supplierId, LocalDate from, LocalDate to, Integer page, Integer size) {
        int p = PageHelper.clampPage(page);
        int s = PageHelper.clampSize(size);
        long total = purchaseOrderDao.count(status, supplierId, from, to);
        return new PageData<>(purchaseOrderDao.list(status, supplierId, from, to, p, s), total, p, s);
    }

    public Map<String, Object> detail(long poId) {
        var header = purchaseOrderDao.findHeader(poId)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "采购单不存在"));
        Map<String, Object> data = new LinkedHashMap<>(header);
        data.put("items", purchaseOrderDao.findItems(poId));
        return data;
    }

    @Transactional
    public Map<String, Object> create(CreatePoRequest req) {
        var items = req.items().stream()
                .map(i -> Map.of(
                        "book_id", i.bookId(),
                        "quantity", i.quantity(),
                        "unit_price", i.unitPrice()))
                .toList();
        String json;
        try {
            json = objectMapper.writeValueAsString(items);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
        AtomicLong poId = new AtomicLong();
        procedures.createPurchaseOrder(req.supplierId(), req.expectedDate(), req.note(), json, poId::set);
        return Map.of("poId", poId.get(), "poNo", purchaseOrderDao.findPoNo(poId.get()));
    }

    @Transactional
    public Map<String, Object> receive(long poId, ReceiveRequest req) {
        var items = req.items().stream()
                .map(i -> Map.of("po_item_id", i.poItemId(), "quantity", i.quantity()))
                .toList();
        String json;
        try {
            json = objectMapper.writeValueAsString(items);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
        long receiptId = procedures.receivePurchase(poId, json);
        return Map.of(
                "receiptId",
                receiptId,
                "receiptNo",
                purchaseOrderDao.findReceiptNo(receiptId),
                "poStatus",
                purchaseOrderDao.findPoStatus(poId));
    }

    public record PoItemRequest(long bookId, int quantity, BigDecimal unitPrice) {
    }

    public record CreatePoRequest(
            long supplierId, LocalDate expectedDate, String note, List<PoItemRequest> items) {
    }

    public record ReceiveLine(long poItemId, int quantity) {
    }

    public record ReceiveRequest(String note, List<ReceiveLine> items) {
    }
}