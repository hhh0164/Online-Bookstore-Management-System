package com.example.staff.api;

public class ApiException extends RuntimeException {

    public ApiException(String message) {
        super(message);
    }
}