package com.example.bookstore.web;

import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.service.trading.CustomerAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CustomerAuthController {

    private final CustomerAuthService customerAuthService;

    public CustomerAuthController(CustomerAuthService customerAuthService) {
        this.customerAuthService = customerAuthService;
    }

    @GetMapping("/web/login")
    public String loginPage(Model model) {
        model.addAttribute("title", "顾客登录");
        return "login";
    }

    @PostMapping("/web/login")
    public String login(
            @RequestParam String loginId,
            @RequestParam String password,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            customerAuthService.login(loginId, password, request);
            return "redirect:/web/books";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/web/login";
        }
    }

    @GetMapping("/web/register")
    public String registerPage(Model model) {
        model.addAttribute("title", "顾客注册");
        return "register";
    }

    @PostMapping("/web/register")
    public String register(
            @RequestParam String loginId,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String name,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            RedirectAttributes redirectAttributes) {
        try {
            if (!password.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("error", "两次密码不一致");
                return "redirect:/web/register";
            }
            customerAuthService.register(loginId, password, name, address, phone, email);
            redirectAttributes.addFlashAttribute("error", "注册成功，请登录");
            return "redirect:/web/login";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/web/register";
        }
    }

    @PostMapping("/web/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/web/books";
    }
}