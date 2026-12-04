package com.example.bookstore.api;

import com.example.bookstore.dto.ApiResponse;
import com.example.bookstore.service.supply.BookService;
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
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long publisherId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        var data = bookService.list(keyword, publisherId, authorId, status, page, size);
        return ApiResponse.ok(Map.of("items", data.items(), "total", data.total(), "page", data.page(), "size", data.size()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> get(@PathVariable long id) {
        return ApiResponse.ok(bookService.get(id));
    }

    @PostMapping
    public ApiResponse<Map<String, Long>> create(@RequestBody BookService.BookRequest body) {
        return ApiResponse.ok(Map.of("id", bookService.create(body)));
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable long id, @RequestBody BookService.BookRequest body) {
        bookService.update(id, body);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable long id) {
        bookService.softDelete(id);
        return ApiResponse.ok(null);
    }
}