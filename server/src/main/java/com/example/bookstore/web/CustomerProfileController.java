package com.example.bookstore.web;

import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.service.trading.CustomerAuthService;
import com.example.bookstore.service.trading.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CustomerProfileController {

    private final CustomerAuthService customerAuthService;
    private final CustomerService customerService;

    public CustomerProfileController(
            CustomerAuthService customerAuthService, CustomerService customerService) {
        this.customerAuthService = customerAuthService;
        this.customerService = customerService;
    }

    @GetMapping("/web/profile")
    public String profile(HttpSession session, Model model) {
        long customerId = customerAuthService.currentCustomerId(session);
        model.addAttribute("title", "个人信息");
        model.addAttribute("customer", customerService.get(customerId));
        return "profile";
    }

    @PostMapping("/web/profile")
    public String updateProfile(@RequestParam String name,
                                @RequestParam(required = false) String address,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String email,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        long customerId = customerAuthService.currentCustomerId(session);
        try {
            var updated = customerService.updateProfile(customerId, name, address, phone, email);
            session.setAttribute("customerName", updated.get("name"));
            redirectAttributes.addFlashAttribute("message", "个人信息已保存");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/web/profile";
    }
}
