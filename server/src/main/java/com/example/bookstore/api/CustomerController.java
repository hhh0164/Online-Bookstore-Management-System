package com.example.bookstore.api;

import com.example.bookstore.config.StaffApiInterceptor;
import com.example.bookstore.dto.ApiResponse;
import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.service.trading.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer creditLevelId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        var data = customerService.list(keyword, creditLevelId, status, page, size);
        return ApiResponse.ok(Map.of("items", data.items(), "total", data.total(), "page", data.page(), "size", data.size()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> get(@PathVariable long id) {
        return ApiResponse.ok(customerService.get(id));
    }

    @PutMapping("/{id}/credit-level")
    public ApiResponse<Map<String, Object>> changeCreditLevel(
            @PathVariable long id, @RequestBody CreditLevelRequest body, HttpSession session) {
        Object role = session == null ? null : session.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            throw new BusinessException("FORBIDDEN", "只有管理员可以调整信用等级");
        }
        return ApiResponse.ok(customerService.changeCreditLevel(id, body.creditLevelId()));
    }

    @GetMapping("/{id}/transactions")
    public ApiResponse<Map<String, Object>> transactions(
            @PathVariable long id,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        var data = customerService.transactions(id, page, size);
        return ApiResponse.ok(Map.of("items", data.items(), "total", data.total(), "page", data.page(), "size", data.size()));
    }

    @PostMapping("/{id}/recharge")
    public ApiResponse<Map<String, Object>> recharge(
            @PathVariable long id, @RequestBody RechargeRequest body, HttpSession session) {
        Long staffId = staffId(session);
        return ApiResponse.ok(
                customerService.recharge(id, body.amount(), staffId, body.note()));
    }

    private Long staffId(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object id = session.getAttribute(StaffApiInterceptor.SESSION_STAFF_ID);
        return id instanceof Long l ? l : null;
    }

    public record RechargeRequest(BigDecimal amount, String note) {
    }

    public record CreditLevelRequest(int creditLevelId) {
    }
}