package com.example.bookstore.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "登录 ID 不能为空") String loginId,
        @NotBlank(message = "密码不能为空") String password
) {
}
