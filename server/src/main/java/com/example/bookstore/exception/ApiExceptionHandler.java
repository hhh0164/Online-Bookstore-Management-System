package com.example.bookstore.exception;

import com.example.bookstore.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

/**
 * /api/** 的统一异常处理，返回 JSON，不返回堆栈。
 */
@RestControllerAdvice(basePackages = "com.example.bookstore.api")
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex) {
        log.warn("Business error: code={}, message={}", ex.getCode(), ex.getMessage());
        return ResponseEntity.status(statusFor(ex.getCode()))
                .body(ApiResponse.error(ex.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, Object>>> handleValidation(
            MethodArgumentNotValidException ex) {
        List<Map<String, String>> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", error.getDefaultMessage() == null
                                ? "参数不合法" : error.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>("VALIDATION_ERROR", "参数校验失败",
                        Map.of("fieldErrors", fieldErrors)));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleSql(DataAccessException ex) {
        BusinessException mapped = SqlExceptionMapper.map(ex);
        if (mapped != null) {
            return handleBusiness(mapped);
        }
        log.error("Database error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("INTERNAL_ERROR", "数据库操作失败"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
        log.error("Unhandled API exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("INTERNAL_ERROR", "服务器内部错误"));
    }

    private HttpStatus statusFor(String code) {
        return switch (code) {
            case "UNAUTHORIZED" -> HttpStatus.UNAUTHORIZED;
            case "FORBIDDEN" -> HttpStatus.FORBIDDEN;
            case "NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "STOCK_NOT_ENOUGH", "CREDIT_LIMIT_EXCEEDED", "ORDER_ALREADY_SHIPPED",
                 "ORDER_NOT_SHIPPABLE", "SHORTAGE_DUPLICATE",
                 "PURCHASE_ORDER_STATUS_INVALID", "CONFLICT" -> HttpStatus.CONFLICT;
            case "NOT_IMPLEMENTED" -> HttpStatus.NOT_IMPLEMENTED;
            case "VALIDATION_ERROR", "BAD_REQUEST" -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.BAD_REQUEST;
        };
    }
}
