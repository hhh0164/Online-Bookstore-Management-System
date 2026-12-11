package com.example.bookstore.service.trading;

import com.example.bookstore.config.CustomerWebInterceptor;
import com.example.bookstore.dao.trading.CustomerDao;
import com.example.bookstore.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerAuthServiceTest {

    @Mock
    private CustomerDao customerDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    private CustomerAuthService customerAuthService;

    @BeforeEach
    void setUp() {
        customerAuthService = new CustomerAuthService(customerDao, passwordEncoder);
    }

    @Test
    void loginWritesCustomerSession() {
        var customer = new CustomerDao.CustomerRow(7L, "cust01", "hash", "顾客甲", "ACTIVE");
        when(customerDao.findByLoginId("cust01")).thenReturn(Optional.of(customer));
        when(passwordEncoder.matches("admin123", "hash")).thenReturn(true);

        MockHttpServletRequest request = new MockHttpServletRequest();
        customerAuthService.login("cust01", "admin123", request);

        assertEquals(7L, request.getSession().getAttribute(CustomerWebInterceptor.SESSION_CUSTOMER_ID));
        assertEquals("顾客甲", request.getSession().getAttribute("customerName"));
    }

    @Test
    void rejectsDisabledCustomer() {
        var customer = new CustomerDao.CustomerRow(7L, "cust01", "hash", "顾客甲", "DISABLED");
        when(customerDao.findByLoginId("cust01")).thenReturn(Optional.of(customer));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> customerAuthService.login("cust01", "admin123", new MockHttpServletRequest()));
        assertEquals("UNAUTHORIZED", ex.getCode());
    }

    @Test
    void rejectsDuplicateRegistration() {
        when(customerDao.findByLoginId("cust01"))
                .thenReturn(Optional.of(new CustomerDao.CustomerRow(
                        7L, "cust01", "hash", "顾客甲", "ACTIVE")));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> customerAuthService.register(
                        "cust01", "admin123", "顾客甲", null, null, null));
        assertEquals("CONFLICT", ex.getCode());
    }

    @Test
    void hashesPasswordWhenRegistering() {
        when(customerDao.findByLoginId("newuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret123")).thenReturn("bcrypt-hash");

        customerAuthService.register("newuser", "secret123", "新顾客", "地址", "电话", "a@example.com");

        verify(customerDao).insert("newuser", "bcrypt-hash", "新顾客", "地址", "电话", "a@example.com");
    }
}
