package com.example.bookstore.api;

import com.example.bookstore.dto.ApiResponse;
import com.example.bookstore.service.supply.InventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(required = false) Boolean lowStock,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        var data = inventoryService.list(lowStock, page, size);
        return ApiResponse.ok(Map.of("items", data.items(), "total", data.total(), "page", data.page(), "size", data.size()));
    }

    @GetMapping("/{bookId}")
    public ApiResponse<Map<String, Object>> get(@PathVariable long bookId) {
        return ApiResponse.ok(inventoryService.get(bookId));
    }

    @PostMapping("/scan-low-stock")
    public ApiResponse<Void> scanLowStock() {
        inventoryService.scanLowStockShortages();
        return ApiResponse.ok(null);
    }

    @PostMapping("/{bookId}/adjust")
    public ApiResponse<Map<String, Object>> adjust(
            @PathVariable long bookId, @RequestBody AdjustRequest body) {
        var row = inventoryService.adjust(bookId, body.changeQty());
        return ApiResponse.ok(Map.of(
                "bookId", row.get("bookId"),
                "stockQty", row.get("stockQty"),
                "safetyStock", row.get("safetyStock")));
    }

    public record AdjustRequest(int changeQty, String reason) {
    }
}