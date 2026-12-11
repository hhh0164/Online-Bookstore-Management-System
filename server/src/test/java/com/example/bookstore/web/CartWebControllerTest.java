package com.example.bookstore.web;

import com.example.bookstore.service.supply.BookService;
import com.example.bookstore.service.trading.CustomerAuthService;
import com.example.bookstore.service.trading.CustomerService;
import com.example.bookstore.service.trading.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class CartWebControllerTest {

    @Mock
    private BookService bookService;

    @Mock
    private CustomerAuthService customerAuthService;

    @Mock
    private CustomerService customerService;

    @Mock
    private OrderService orderService;

    private MockMvc mockMvc;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        CartWebController controller = new CartWebController(
                bookService, customerAuthService, customerService, orderService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setViewResolvers(new InternalResourceViewResolver("/WEB-INF/views/", ".html"))
                .build();
        session = new MockHttpSession();
    }

    @Test
    void addUpdateRemoveAndClearCart() throws Exception {
        when(bookService.get(1L)).thenReturn(Map.of(
                "bookId", 1L,
                "title", "测试图书",
                "price", new BigDecimal("10.00"),
                "stockQty", 5));

        mockMvc.perform(post("/web/cart/add")
                        .param("bookId", "1")
                        .param("quantity", "2")
                        .session(session))
                .andExpect(status().is3xxRedirection());

        MvcResult added = mockMvc.perform(get("/web/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"))
                .andReturn();
        assertEquals(new BigDecimal("20.00"), added.getModelAndView().getModel().get("total"));

        mockMvc.perform(post("/web/cart/update")
                        .param("bookId", "1")
                        .param("quantity", "3")
                        .session(session))
                .andExpect(status().is3xxRedirection());

        MvcResult updated = mockMvc.perform(get("/web/cart").session(session)).andReturn();
        assertEquals(new BigDecimal("30.00"), updated.getModelAndView().getModel().get("total"));

        mockMvc.perform(post("/web/cart/remove")
                        .param("bookId", "1")
                        .session(session))
                .andExpect(status().is3xxRedirection());

        MvcResult removed = mockMvc.perform(get("/web/cart").session(session)).andReturn();
        assertEquals(BigDecimal.ZERO, removed.getModelAndView().getModel().get("total"));

        mockMvc.perform(post("/web/cart/add")
                        .param("bookId", "1")
                        .param("quantity", "1")
                        .session(session))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/web/cart/clear").session(session))
                .andExpect(status().is3xxRedirection());

        MvcResult cleared = mockMvc.perform(get("/web/cart").session(session)).andReturn();
        assertEquals(BigDecimal.ZERO, cleared.getModelAndView().getModel().get("total"));
    }

    @Test
    void checkoutPageShowsCartAndCustomer() throws Exception {
        when(bookService.get(1L)).thenReturn(Map.of(
                "bookId", 1L,
                "title", "测试图书",
                "price", new BigDecimal("12.50"),
                "stockQty", 5));
        when(customerAuthService.currentCustomerId(session)).thenReturn(1L);
        when(customerService.get(1L)).thenReturn(Map.of(
                "customerId", 1L,
                "name", "顾客",
                "address", "地址",
                "phone", "电话"));

        mockMvc.perform(post("/web/cart/add")
                        .param("bookId", "1")
                        .param("quantity", "2")
                        .session(session))
                .andExpect(status().is3xxRedirection());

        MvcResult result = mockMvc.perform(get("/web/checkout").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("checkout"))
                .andReturn();
        assertEquals(new BigDecimal("25.00"), result.getModelAndView().getModel().get("total"));
        assertEquals("顾客", ((Map<?, ?>) result.getModelAndView().getModel().get("customer")).get("name"));
    }

    @Test
    void checkoutSubmitsOrderAndClearsCart() throws Exception {
        when(customerAuthService.currentCustomerId(session)).thenReturn(1L);
        when(orderService.placeOrder(eq(1L), eq("地址"), eq("顾客"), eq("电话"), anyList()))
                .thenReturn(9L);

        mockMvc.perform(post("/web/cart/add")
                        .param("bookId", "1")
                        .param("quantity", "1")
                        .session(session))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/web/checkout")
                        .param("shipAddress", "地址")
                        .param("contactName", "顾客")
                        .param("contactPhone", "电话")
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/orders/9"));

        assertNull(session.getAttribute(CartWebController.SESSION_CART));
    }
}
