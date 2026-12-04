package com.example.bookstore.dto;

/**
 * 当前登录店员信息，不包含密码哈希。
 */
public record StaffInfo(Long staffId, String loginId, String name, String role) {
}
