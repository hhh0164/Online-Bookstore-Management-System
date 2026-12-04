package com.example.bookstore.api;

import com.example.bookstore.dto.ApiResponse;
import com.example.bookstore.service.supply.ShortageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/shortages")
public class ShortageController {

    private final ShortageService shortageService;

    public ShortageController(ShortageService shortageService) {
        this.shortageService = shortageService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        var data = shortageService.list(status, bookId, page, size);
        return ApiResponse.ok(Map.of("items", data.items(), "total", data.total(), "page", data.page(), "size", data.size()));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> register(@RequestBody ShortageService.RegisterRequest body) {
        return ApiResponse.ok(shortageService.register(body));
    }

    @PostMapping("/{id}/purchase")
    public ApiResponse<Map<String, Object>> purchase(
            @PathVariable long id, @RequestBody ShortageService.PurchaseFromShortageRequest body) {
        return ApiResponse.ok(shortageService.createPurchaseFromShortage(id, body));
    }
}