package com.example.bookstore;

import com.example.bookstore.dto.ApiResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkeletonTest {

    @Test
    void apiResponseOkCarriesData() {
        ApiResponse<String> response = ApiResponse.ok("bookstore");
        assertEquals("OK", response.code());
        assertEquals("success", response.message());
        assertEquals("bookstore", response.data());
    }
}
