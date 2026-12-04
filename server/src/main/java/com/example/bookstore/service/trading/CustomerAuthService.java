package com.example.bookstore.service.trading;

import com.example.bookstore.config.CustomerWebInterceptor;
import com.example.bookstore.dao.trading.CustomerDao;
import com.example.bookstore.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CustomerAuthService {

    private final CustomerDao customerDao;
    private final PasswordEncoder passwordEncoder;

    public CustomerAuthService(CustomerDao customerDao, PasswordEncoder passwordEncoder) {
        this.customerDao = customerDao;
        this.passwordEncoder = passwordEncoder;
    }

    public void login(String loginId, String password, HttpServletRequest request) {
        var c = customerDao.findByLoginId(loginId)
                .orElseThrow(() -> new BusinessException("UNAUTHORIZED", "用户名或密码错误"));
        if (!"ACTIVE".equals(c.status())) {
            throw new BusinessException("UNAUTHORIZED", "账户已停用");
        }
        if (!passwordEncoder.matches(password, c.passwordHash())) {
            throw new BusinessException("UNAUTHORIZED", "用户名或密码错误");
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(CustomerWebInterceptor.SESSION_CUSTOMER_ID, c.customerId());
        session.setAttribute("customerName", c.name());
        request.changeSessionId();
    }

    public void register(
            String loginId,
            String password,
            String name,
            String address,
            String phone,
            String email) {
        if (customerDao.findByLoginId(loginId).isPresent()) {
            throw new BusinessException("CONFLICT", "登录 ID 已存在");
        }
        String hash = passwordEncoder.encode(password);
        customerDao.insert(loginId, hash, name, address, phone, email);
    }

    public long currentCustomerId(HttpSession session) {
        if (session == null) {
            throw new BusinessException("UNAUTHORIZED", "请先登录");
        }
        Object id = session.getAttribute(CustomerWebInterceptor.SESSION_CUSTOMER_ID);
        if (!(id instanceof Long customerId)) {
            throw new BusinessException("UNAUTHORIZED", "请先登录");
        }
        return customerId;
    }
}