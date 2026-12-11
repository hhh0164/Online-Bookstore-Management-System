package com.example.bookstore.service.trading;

import com.example.bookstore.dao.trading.CustomerDao;
import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.support.ProcedureSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerDao customerDao;

    @Mock
    private ProcedureSupport procedures;

    @Mock
    private JdbcTemplate jdbcTemplate;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService(customerDao, procedures, jdbcTemplate);
    }

    @Test
    void changesCreditLevelWhenLevelExists() {
        Map<String, Object> customer = Map.of("customerId", 1L, "creditLevelId", 3);
        when(customerDao.findDetail(1L)).thenReturn(Optional.of(customer));
        when(customerDao.findCreditLevel(5))
                .thenReturn(Optional.of(Map.of("levelId", 5, "levelName", "五星")));

        customerService.changeCreditLevel(1L, 5);

        verify(customerDao).updateCreditLevel(1L, 5);
    }

    @Test
    void rejectsUnknownCreditLevel() {
        when(customerDao.findDetail(1L)).thenReturn(Optional.of(Map.of("customerId", 1L)));
        when(customerDao.findCreditLevel(99)).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> customerService.changeCreditLevel(1L, 99));
        assertEquals("NOT_FOUND", ex.getCode());
    }

    @Test
    void updatesCustomerProfile() {
        when(customerDao.findDetail(1L))
                .thenReturn(Optional.of(Map.of("customerId", 1L, "name", "张三")));

        customerService.updateProfile(1L, " 张三 ", "武汉", "13800000000", "a@example.com");

        verify(customerDao).updateProfile(1L, "张三", "武汉", "13800000000", "a@example.com");
    }

    @Test
    void rejectsBlankProfileName() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> customerService.updateProfile(1L, " ", "武汉", null, null));
        assertEquals("VALIDATION_ERROR", ex.getCode());
    }
}
