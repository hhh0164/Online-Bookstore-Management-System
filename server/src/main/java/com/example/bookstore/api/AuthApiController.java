package com.example.bookstore.api;

import com.example.bookstore.dto.ApiResponse;
import com.example.bookstore.dto.LoginRequest;
import com.example.bookstore.dto.StaffInfo;
import com.example.bookstore.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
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

    private final AuthService authService;

    public AuthApiController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.ok("bookstore-server");
    }

    @PostMapping("/login")
    public ApiResponse<StaffInfo> login(
            @Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return ApiResponse.ok(authService.login(request.loginId(), request.password(), httpRequest));
    }

    @GetMapping("/me")
    public ApiResponse<StaffInfo> me(HttpSession session) {
        return ApiResponse.ok(authService.current(session));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpSession session) {
        authService.logout(session);
        return ApiResponse.ok(null);
    }
}