package com.example.bookstore.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CustomerAuthController {

    @GetMapping("/web/login")
    public String loginPage(Model model) {
        model.addAttribute("title", "顾客登录");
        return "login";
    }

    @PostMapping("/web/login")
    public String login(@RequestParam String loginId,
                        @RequestParam String password,
                        RedirectAttributes redirectAttributes) {
        // TODO(B): 接入 customer 表 + BCrypt，成功后写入 Session。
        redirectAttributes.addFlashAttribute("error", "顾客登录服务待接入 customer 表");
        return "redirect:/web/login";
    }

    @GetMapping("/web/register")
    public String registerPage(Model model) {
        model.addAttribute("title", "顾客注册");
        return "register";
    }

    @PostMapping("/web/register")
    public String register(@RequestParam String loginId,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           RedirectAttributes redirectAttributes) {
        // TODO(B): 校验重复登录 ID、BCrypt 哈希、写 customer 表。
        redirectAttributes.addFlashAttribute("error", "顾客注册服务待接入 customer 表");
        return "redirect:/web/register";
    }

    @PostMapping("/web/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/web/books";
    }
}
