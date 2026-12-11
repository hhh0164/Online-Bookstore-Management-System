package com.example.bookstore.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaffApiInterceptorTest {

    @Test
    void rejectsRequestWithoutStaffSession() throws Exception {
        StaffApiInterceptor interceptor = new StaffApiInterceptor(new BookstoreProperties());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/orders");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("UNAUTHORIZED"));
    }

    @Test
    void allowsRequestWithStaffSession() throws Exception {
        StaffApiInterceptor interceptor = new StaffApiInterceptor(new BookstoreProperties());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/orders");
        request.getSession().setAttribute(StaffApiInterceptor.SESSION_STAFF_ID, 1L);

        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
    }

    @Test
    void skipModeAllowsRequestWithoutSession() throws Exception {
        BookstoreProperties properties = new BookstoreProperties();
        properties.setSkipApiAuth(true);
        StaffApiInterceptor interceptor = new StaffApiInterceptor(properties);

        assertTrue(interceptor.preHandle(
                new MockHttpServletRequest("GET", "/api/orders"),
                new MockHttpServletResponse(), new Object()));
    }
}
