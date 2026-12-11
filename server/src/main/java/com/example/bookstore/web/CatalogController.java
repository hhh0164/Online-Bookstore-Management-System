package com.example.bookstore.web;

import com.example.bookstore.service.supply.BookService;
import com.example.bookstore.support.PageHelper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CatalogController {

    private final BookService bookService;

    public CatalogController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/web/books")
    public String books(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            Model model) {
        var data = bookService.list(keyword, null, null, "ON_SALE", PageHelper.clampPage(page), 100);
        model.addAttribute("title", "图书浏览");
        model.addAttribute("books", data.items());
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("page", data.page());
        return "books";
    }

    @GetMapping("/web/books/{id}")
    public String book(@PathVariable long id, Model model) {
        model.addAttribute("title", "图书详情");
        model.addAttribute("book", bookService.get(id));
        return "book";
    }
}