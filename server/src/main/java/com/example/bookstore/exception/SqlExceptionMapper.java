package com.example.bookstore.exception;

import org.springframework.dao.DataAccessException;

final class SqlExceptionMapper {

    private SqlExceptionMapper() {
    }

    static BusinessException map(DataAccessException ex) {
        String msg = ex.getMostSpecificCause().getMessage();
        if (msg == null) {
            return null;
        }
        String lower = msg.toLowerCase();
        if (lower.contains("stock not enough")) {
            return new BusinessException("STOCK_NOT_ENOUGH", "库存不足");
        }
        if (lower.contains("open shortage already exists")) {
            return new BusinessException("SHORTAGE_DUPLICATE", "该书已有开放缺书记录");
        }
        if (lower.contains("purchase order status invalid")) {
            return new BusinessException("PURCHASE_ORDER_STATUS_INVALID", "采购单状态不允许收货");
        }
        if (lower.contains("at most 4 authors")) {
            return new BusinessException("BAD_REQUEST", "一本书最多 4 位作者");
        }
        if (lower.contains("at most 10 keywords")) {
            return new BusinessException("BAD_REQUEST", "一本书最多 10 个关键字");
        }
        if (lower.contains("credit limit exceeded")) {
            return new BusinessException("CREDIT_LIMIT_EXCEEDED", "余额或信用额度不足");
        }
        if (lower.contains("order not shippable") || lower.contains("order already shipped")) {
            return new BusinessException("ORDER_NOT_SHIPPABLE", "订单状态不允许该操作");
        }
        return null;
    }
}