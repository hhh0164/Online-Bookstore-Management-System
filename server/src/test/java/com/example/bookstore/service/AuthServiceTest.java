package com.example.bookstore.service;

import com.example.bookstore.config.StaffApiInterceptor;
import com.example.bookstore.dao.auth.StaffDao;
import com.example.bookstore.dto.StaffInfo;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private StaffDao staffDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(staffDao, passwordEncoder);
    }

    @Test
    void loginWritesStaffSession() {
        var staff = new StaffDao.StaffRow(1L, "admin", "hash", "管理员", "ADMIN");
        when(staffDao.findByLoginId("admin")).thenReturn(Optional.of(staff));
        when(passwordEncoder.matches("admin123", "hash")).thenReturn(true);

        MockHttpServletRequest request = new MockHttpServletRequest();
        StaffInfo info = authService.login("admin", "admin123", request);

        assertEquals("admin", info.loginId());
        assertEquals(1L, request.getSession().getAttribute(StaffApiInterceptor.SESSION_STAFF_ID));
        assertEquals("ADMIN", request.getSession().getAttribute("role"));
    }

    @Test
    void rejectsWrongPassword() {
        var staff = new StaffDao.StaffRow(1L, "admin", "hash", "管理员", "ADMIN");
        when(staffDao.findByLoginId("admin")).thenReturn(Optional.of(staff));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login("admin", "wrong", new MockHttpServletRequest()));
        assertEquals("UNAUTHORIZED", ex.getCode());
    }

    @Test
    void rejectsUnknownStaff() {
        when(staffDao.findByLoginId("missing")).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login("missing", "x", new MockHttpServletRequest()));
        assertEquals("UNAUTHORIZED", ex.getCode());
    }

    @Test
    void treatsSqlInjectionLikeLoginIdAsNormalInput() {
        String malicious = "admin' OR '1'='1";
        when(staffDao.findByLoginId(malicious)).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(malicious, "x", new MockHttpServletRequest()));
        assertEquals("UNAUTHORIZED", ex.getCode());
    }
}
