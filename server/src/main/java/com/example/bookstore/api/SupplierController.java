package com.example.bookstore.api;

import com.example.bookstore.dto.ApiResponse;
import com.example.bookstore.service.supply.SupplierService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        var data = supplierService.list(keyword, status, page, size);
        return ApiResponse.ok(Map.of("items", data.items(), "total", data.total(), "page", data.page(), "size", data.size()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> get(@PathVariable long id) {
        return ApiResponse.ok(supplierService.get(id));
    }

    @PostMapping
    public ApiResponse<Map<String, Long>> create(@RequestBody SupplierService.SupplierRequest body) {
        return ApiResponse.ok(Map.of("id", supplierService.create(body)));
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable long id, @RequestBody SupplierService.SupplierRequest body) {
        supplierService.update(id, body);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deactivate(@PathVariable long id) {
        supplierService.deactivate(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/{id}/books")
    public ApiResponse<?> books(@PathVariable long id) {
        return ApiResponse.ok(supplierService.listBooks(id));
    }

    @PutMapping("/{supplierId}/books/{bookId}")
    public ApiResponse<Void> upsertBook(
            @PathVariable long supplierId,
            @PathVariable long bookId,
            @RequestBody SupplierService.SupplierBookRequest body) {
        supplierService.upsertBook(supplierId, bookId, body);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{supplierId}/books/{bookId}")
    public ApiResponse<Void> deleteBook(@PathVariable long supplierId, @PathVariable long bookId) {
        supplierService.deleteBook(supplierId, bookId);
        return ApiResponse.ok(null);
    }
}