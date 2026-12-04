package com.example.bookstore.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 店员 API 登录校验：未登录返回 401 JSON，不重定向。
 */
@Component
public class StaffApiInterceptor implements HandlerInterceptor {

    public static final String SESSION_STAFF_ID = "staffId";

    private final BookstoreProperties properties;

    public StaffApiInterceptor(BookstoreProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (properties.isSkipApiAuth()) {
            return true;
        }
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SESSION_STAFF_ID) != null) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":\"UNAUTHORIZED\",\"message\":\"请先登录\",\"data\":null}");
        return false;
    }
}