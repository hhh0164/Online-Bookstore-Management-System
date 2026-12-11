package com.example.bookstore.service.trading;

import com.example.bookstore.common.PageData;
import com.example.bookstore.dao.trading.OrderDao;
import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.support.PageHelper;
import com.example.bookstore.support.ProcedureSupport;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderDao orderDao;
    private final ProcedureSupport procedures;
    private final ObjectMapper objectMapper;

    public OrderService(OrderDao orderDao, ProcedureSupport procedures, ObjectMapper objectMapper) {
        this.orderDao = orderDao;
        this.procedures = procedures;
        this.objectMapper = objectMapper;
    }

    public PageData<Map<String, Object>> list(
            String status,
            String paymentStatus,
            Long customerId,
            LocalDate from,
            LocalDate to,
            Integer page,
            Integer size) {
        int p = PageHelper.clampPage(page);
        int s = PageHelper.clampSize(size);
        long total = orderDao.count(status, paymentStatus, customerId, from, to);
        return new PageData<>(orderDao.list(status, paymentStatus, customerId, from, to, p, s), total, p, s);
    }

    public Map<String, Object> detail(long orderId) {
        var header = orderDao.findHeader(orderId)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "订单不存在"));
        Map<String, Object> data = new LinkedHashMap<>(header);
        data.put("items", orderDao.findItems(orderId));
        data.put("shipments", orderDao.findShipments(orderId));
        return data;
    }

    public void assertCustomerOwns(long orderId, long customerId) {
        var h = orderDao.findHeader(orderId)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "订单不存在"));
        long oid = ((Number) h.get("customerId")).longValue();
        if (oid != customerId) {
            throw new BusinessException("FORBIDDEN", "无权查看该订单");
        }
    }

    @Transactional
    public long placeOrder(
            long customerId,
            String shipAddress,
            String contactName,
            String contactPhone,
            List<OrderLine> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new BusinessException("BAD_REQUEST", "订单明细不能为空");
        }
        String json = toJson(lines.stream()
                .map(l -> Map.of("book_id", l.bookId(), "quantity", l.quantity()))
                .toList());
        return procedures.placeOrder(customerId, shipAddress, contactName, contactPhone, json);
    }

    @Transactional
    public Map<String, Object> ship(long orderId, Long operatorStaffId, String carrier, String trackingNo) {
        long shipmentId = procedures.shipOrder(orderId, operatorStaffId, carrier, trackingNo);
        var detail = detail(orderId);
        return Map.of(
                "shipmentId",
                shipmentId,
                "orderStatus",
                detail.get("status"),
                "paymentStatus",
                detail.get("paymentStatus"));
    }

    @Transactional
    public void cancel(long orderId) {
        Map<String, Object> detail = detail(orderId);
        if (!"CREATED".equals(detail.get("status"))) {
            throw new BusinessException("ORDER_NOT_SHIPPABLE", "当前订单状态不允许取消");
        }
        procedures.cancelOrder(orderId);
    }

    private String toJson(Object body) {
        try {
            return objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    public record OrderLine(long bookId, int quantity) {
    }
}