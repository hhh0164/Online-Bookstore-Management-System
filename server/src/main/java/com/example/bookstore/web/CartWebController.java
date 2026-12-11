package com.example.bookstore.web;

import com.example.bookstore.service.supply.BookService;
import com.example.bookstore.service.trading.CustomerAuthService;
import com.example.bookstore.service.trading.CustomerService;
import com.example.bookstore.service.trading.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class CartWebController {

    public static final String SESSION_CART = "cart";

    private final BookService bookService;
    private final CustomerAuthService customerAuthService;
    private final CustomerService customerService;
    private final OrderService orderService;

    public CartWebController(
            BookService bookService, CustomerAuthService customerAuthService,
            CustomerService customerService, OrderService orderService) {
        this.bookService = bookService;
        this.customerAuthService = customerAuthService;
        this.customerService = customerService;
        this.orderService = orderService;
    }

    @PostMapping("/web/cart/add")
    public String addToCart(
            @RequestParam long bookId, @RequestParam(defaultValue = "1") int quantity, HttpSession session) {
        int qty = Math.max(1, Math.min(quantity, 999));
        List<CartLine> cart = getCart(session);
        boolean found = false;
        for (CartLine line : cart) {
            if (line.bookId == bookId) {
                line.quantity = Math.min(999, line.quantity + qty);
                found = true;
                break;
            }
        }
        if (!found) {
            cart.add(new CartLine(bookId, qty));
        }
        session.setAttribute(SESSION_CART, cart);
        return "redirect:/web/cart";
    }

    @GetMapping("/web/cart")
    public String viewCart(HttpSession session, Model model) {
        model.addAttribute("title", "购物车");
        List<Map<String, Object>> rows = cartRows(session);
        model.addAttribute("cartLines", rows);
        model.addAttribute("total", cartTotal(rows));
        return "cart";
    }

    @PostMapping("/web/cart/update")
    public String updateCart(@RequestParam long bookId, @RequestParam int quantity, HttpSession session) {
        List<CartLine> cart = getCart(session);
        cart.removeIf(line -> line.bookId == bookId && quantity <= 0);
        for (CartLine line : cart) {
            if (line.bookId == bookId && quantity > 0) {
                line.quantity = Math.min(quantity, 999);
                break;
            }
        }
        session.setAttribute(SESSION_CART, cart);
        return "redirect:/web/cart";
    }

    @PostMapping("/web/cart/remove")
    public String removeFromCart(@RequestParam long bookId, HttpSession session) {
        List<CartLine> cart = getCart(session);
        cart.removeIf(line -> line.bookId == bookId);
        session.setAttribute(SESSION_CART, cart);
        return "redirect:/web/cart";
    }

    @PostMapping("/web/cart/clear")
    public String clearCart(HttpSession session) {
        session.removeAttribute(SESSION_CART);
        return "redirect:/web/cart";
    }

    @GetMapping("/web/checkout")
    public String checkoutPage(HttpSession session, Model model) {
        model.addAttribute("title", "结算");
        List<Map<String, Object>> rows = cartRows(session);
        model.addAttribute("cartLines", rows);
        model.addAttribute("total", cartTotal(rows));
        if (rows.isEmpty()) {
            model.addAttribute("error", "购物车为空");
        }
        try {
            long customerId = customerAuthService.currentCustomerId(session);
            model.addAttribute("customer", customerService.get(customerId));
        } catch (Exception ignored) {
            // 未登录由拦截器处理；这里只保证页面可渲染。
        }
        return "checkout";
    }

    @PostMapping("/web/checkout")
    public String checkout(
            @RequestParam String shipAddress,
            @RequestParam(required = false) String contactName,
            @RequestParam(required = false) String contactPhone,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            long customerId = customerAuthService.currentCustomerId(session);
            List<CartLine> cart = getCart(session);
            if (cart.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "购物车为空");
                return "redirect:/web/cart";
            }
            var lines = cart.stream().map(c -> new OrderService.OrderLine(c.bookId, c.quantity)).toList();
            long orderId = orderService.placeOrder(customerId, shipAddress, contactName, contactPhone, lines);
            session.removeAttribute(SESSION_CART);
            return "redirect:/web/orders/" + orderId;
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/web/checkout";
        }
    }

    @SuppressWarnings("unchecked")
    private List<CartLine> getCart(HttpSession session) {
        Object raw = session.getAttribute(SESSION_CART);
        if (raw instanceof List<?> list && !list.isEmpty() && list.getFirst() instanceof CartLine) {
            return (List<CartLine>) raw;
        }
        return new ArrayList<>();
    }

    private List<Map<String, Object>> cartRows(HttpSession session) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (CartLine line : getCart(session)) {
            try {
                var book = bookService.get(line.bookId);
                Map<String, Object> row = new java.util.LinkedHashMap<>(book);
                row.put("bookId", line.bookId);
                row.put("quantity", line.quantity);
                row.put("amount", new java.math.BigDecimal(book.get("price").toString())
                        .multiply(java.math.BigDecimal.valueOf(line.quantity)));
                rows.add(row);
            } catch (Exception ignored) {
                // 图书已不存在时跳过，避免购物车页面整体失败。
            }
        }
        return rows;
    }

    private java.math.BigDecimal cartTotal(List<Map<String, Object>> rows) {
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (Map<String, Object> row : rows) {
            total = total.add((java.math.BigDecimal) row.get("amount"));
        }
        return total;
    }

    public static class CartLine implements java.io.Serializable {
        public long bookId;
        public int quantity;

        public CartLine(long bookId, int quantity) {
            this.bookId = bookId;
            this.quantity = quantity;
        }
    }
}