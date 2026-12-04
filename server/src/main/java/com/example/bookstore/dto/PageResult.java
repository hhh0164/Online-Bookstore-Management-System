package com.example.bookstore.dto;

import java.util.List;

/**
 * 统一分页响应。
 */
public record PageResult<T>(List<T> items, long total, int page, int size) {
}
