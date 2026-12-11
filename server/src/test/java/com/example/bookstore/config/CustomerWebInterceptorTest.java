package com.example.bookstore.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerWebInterceptorTest {

    @Test
    void redirectsAnonymousCustomerToLogin() throws Exception {
        CustomerWebInterceptor interceptor = new CustomerWebInterceptor();
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(
                new MockHttpServletRequest("GET", "/web/orders"), response, new Object()));
        assertEquals("/web/login", response.getRedirectedUrl());
    }

    @Test
    void allowsLoggedInCustomer() throws Exception {
        CustomerWebInterceptor interceptor = new CustomerWebInterceptor();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/web/orders");
        request.getSession().setAttribute(CustomerWebInterceptor.SESSION_CUSTOMER_ID, 7L);

        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
    }
}
