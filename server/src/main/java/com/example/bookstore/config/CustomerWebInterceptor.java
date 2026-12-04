package com.example.bookstore.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 顾客页面登录校验：未登录跳转 /web/login。
 * 公开页面（图书浏览、登录、注册）由 WebMvcConfig 排除。
 */
public class CustomerWebInterceptor implements HandlerInterceptor {

    public static final String SESSION_CUSTOMER_ID = "customerId";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SESSION_CUSTOMER_ID) != null) {
            return true;
        }

        response.sendRedirect(request.getContextPath() + "/web/login");
        return false;
    }
}
