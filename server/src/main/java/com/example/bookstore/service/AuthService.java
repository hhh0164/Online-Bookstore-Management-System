package com.example.bookstore.service;

import com.example.bookstore.config.StaffApiInterceptor;
import com.example.bookstore.dao.auth.StaffDao;
import com.example.bookstore.dto.StaffInfo;
import com.example.bookstore.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final StaffDao staffDao;
    private final PasswordEncoder passwordEncoder;

    public AuthService(StaffDao staffDao, PasswordEncoder passwordEncoder) {
        this.staffDao = staffDao;
        this.passwordEncoder = passwordEncoder;
    }

    public StaffInfo login(String loginId, String password, HttpServletRequest request) {
        var staff = staffDao.findByLoginId(loginId)
                .orElseThrow(() -> new BusinessException("UNAUTHORIZED", "用户名或密码错误"));
        if (!passwordEncoder.matches(password, staff.passwordHash())) {
            throw new BusinessException("UNAUTHORIZED", "用户名或密码错误");
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(StaffApiInterceptor.SESSION_STAFF_ID, staff.staffId());
        session.setAttribute("loginId", staff.loginId());
        session.setAttribute("name", staff.name());
        session.setAttribute("role", staff.role());
        request.changeSessionId();
        return new StaffInfo(staff.staffId(), staff.loginId(), staff.name(), staff.role());
    }

    public StaffInfo current(HttpSession session) {
        if (session == null) {
            throw new BusinessException("UNAUTHORIZED", "请先登录");
        }
        Object id = session.getAttribute(StaffApiInterceptor.SESSION_STAFF_ID);
        if (!(id instanceof Long staffId)) {
            throw new BusinessException("UNAUTHORIZED", "请先登录");
        }
        return staffDao.findById(staffId)
                .map(s -> new StaffInfo(s.staffId(), s.loginId(), s.name(), s.role()))
                .orElseThrow(() -> new BusinessException("UNAUTHORIZED", "请先登录"));
    }

    public void logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }
}