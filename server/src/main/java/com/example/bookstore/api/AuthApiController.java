package com.example.bookstore.api;

import com.example.bookstore.config.StaffApiInterceptor;
import com.example.bookstore.dto.ApiResponse;
import com.example.bookstore.dto.LoginRequest;
import com.example.bookstore.dto.StaffInfo;
import com.example.bookstore.exception.BusinessException;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.ok("bookstore-server");
    }

    @PostMapping("/login")
    public ApiResponse<StaffInfo> login(@Valid @RequestBody LoginRequest request,
                                        HttpSession session) {
        // TODO(B): 接入 staff 表 + BCryptPasswordEncoder，成功后写入 Session。
        throw new BusinessException("NOT_IMPLEMENTED",
                "店员登录服务待接入 staff 表");
    }

    @GetMapping("/me")
    public ApiResponse<StaffInfo> me(HttpSession session) {
        Object staffId = session.getAttribute(StaffApiInterceptor.SESSION_STAFF_ID);
        if (staffId == null) {
            throw new BusinessException("UNAUTHORIZED", "请先登录");
        }
        return ApiResponse.ok(new StaffInfo(
                ((Number) staffId).longValue(),
                (String) session.getAttribute("loginId"),
                (String) session.getAttribute("name"),
                (String) session.getAttribute("role")));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpSession session) {
        session.invalidate();
        return ApiResponse.ok(null);
    }
}
