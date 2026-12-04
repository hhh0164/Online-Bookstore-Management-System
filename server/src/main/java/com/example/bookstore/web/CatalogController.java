package com.example.bookstore.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CatalogController {

    @GetMapping("/web/books")
    public String books(Model model) {
        model.addAttribute("title", "图书浏览");
        return "books";
    }

    @GetMapping("/web/books/{id}")
    public String book(@PathVariable long id, Model model) {
        model.addAttribute("title", "图书详情");
        model.addAttribute("bookId", id);
        return "book";
    }
}
