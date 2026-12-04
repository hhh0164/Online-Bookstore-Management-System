package com.example.bookstore.web;

import com.example.bookstore.service.trading.CustomerAuthService;
import com.example.bookstore.service.trading.OrderService;
import com.example.bookstore.support.PageHelper;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CustomerOrderWebController {

    private final CustomerAuthService customerAuthService;
    private final OrderService orderService;

    public CustomerOrderWebController(CustomerAuthService customerAuthService, OrderService orderService) {
        this.customerAuthService = customerAuthService;
        this.orderService = orderService;
    }

    @GetMapping("/web/orders")
    public String myOrders(@RequestParam(required = false) Integer page, HttpSession session, Model model) {
        long customerId = customerAuthService.currentCustomerId(session);
        var data = orderService.list(null, null, customerId, null, null, PageHelper.clampPage(page), 20);
        model.addAttribute("title", "我的订单");
        model.addAttribute("orders", data.items());
        return "orders";
    }

    @GetMapping("/web/orders/{id}")
    public String orderDetail(@PathVariable long id, HttpSession session, Model model) {
        long customerId = customerAuthService.currentCustomerId(session);
        orderService.assertCustomerOwns(id, customerId);
        model.addAttribute("title", "订单详情");
        model.addAttribute("order", orderService.detail(id));
        return "order-detail";
    }
}