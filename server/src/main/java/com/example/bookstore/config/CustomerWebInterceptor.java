package com.example.bookstore.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class CustomerWebInterceptor implements HandlerInterceptor {

    public static final String SESSION_CUSTOMER_ID = "customerId";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SESSION_CUSTOMER_ID) != null) {
            return true;
        }
        response.sendRedirect("/web/login");
        return false;
    }
}