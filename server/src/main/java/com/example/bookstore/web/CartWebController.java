package com.example.bookstore.web;

import com.example.bookstore.service.supply.BookService;
import com.example.bookstore.service.trading.CustomerAuthService;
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
    private final OrderService orderService;

    public CartWebController(
            BookService bookService, CustomerAuthService customerAuthService, OrderService orderService) {
        this.bookService = bookService;
        this.customerAuthService = customerAuthService;
        this.orderService = orderService;
    }

    @PostMapping("/web/cart/add")
    public String addToCart(
            @RequestParam long bookId, @RequestParam(defaultValue = "1") int quantity, HttpSession session) {
        List<CartLine> cart = getCart(session);
        boolean found = false;
        for (CartLine line : cart) {
            if (line.bookId == bookId) {
                line.quantity += quantity;
                found = true;
                break;
            }
        }
        if (!found) {
            cart.add(new CartLine(bookId, quantity));
        }
        session.setAttribute(SESSION_CART, cart);
        return "redirect:/web/cart";
    }

    @GetMapping("/web/cart")
    public String viewCart(HttpSession session, Model model) {
        model.addAttribute("title", "购物车");
        List<CartLine> cart = getCart(session);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (CartLine line : cart) {
            var book = bookService.get(line.bookId);
            rows.add(Map.of("bookId", line.bookId, "title", book.get("title"), "quantity", line.quantity, "price", book.get("price")));
        }
        model.addAttribute("cartLines", rows);
        return "cart";
    }

    @GetMapping("/web/checkout")
    public String checkoutPage(HttpSession session, Model model) {
        model.addAttribute("title", "结算");
        if (getCart(session).isEmpty()) {
            model.addAttribute("error", "购物车为空");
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

    public static class CartLine implements java.io.Serializable {
        public long bookId;
        public int quantity;

        public CartLine(long bookId, int quantity) {
            this.bookId = bookId;
            this.quantity = quantity;
        }
    }
}