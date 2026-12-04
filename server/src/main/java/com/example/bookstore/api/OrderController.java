package com.example.bookstore.api;

import com.example.bookstore.config.StaffApiInterceptor;
import com.example.bookstore.dto.ApiResponse;
import com.example.bookstore.service.trading.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        var data = orderService.list(status, paymentStatus, customerId, from, to, page, size);
        return ApiResponse.ok(Map.of("items", data.items(), "total", data.total(), "page", data.page(), "size", data.size()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable long id) {
        return ApiResponse.ok(orderService.detail(id));
    }

    @PostMapping("/{id}/ship")
    public ApiResponse<Map<String, Object>> ship(
            @PathVariable long id, @RequestBody ShipRequest body, HttpSession session) {
        Long staffId = sessionStaffId(session);
        return ApiResponse.ok(orderService.ship(id, staffId, body.carrier(), body.trackingNo()));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable long id) {
        orderService.cancel(id);
        return ApiResponse.ok(null);
    }

    private Long sessionStaffId(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object id = session.getAttribute(StaffApiInterceptor.SESSION_STAFF_ID);
        return id instanceof Long l ? l : null;
    }

    public record ShipRequest(String carrier, String trackingNo, String note) {
    }
}