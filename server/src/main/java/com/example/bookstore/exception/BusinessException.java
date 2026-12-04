package com.example.bookstore.exception;

/**
 * 可预期的业务异常，code 对应 docs/接口约定.md 的错误码。
 */
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
