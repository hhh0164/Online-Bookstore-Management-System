package com.example.bookstore.api;

import com.example.bookstore.exception.ApiExceptionHandler;
import com.example.bookstore.service.trading.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CustomerControllerSecurityTest {

    @Mock
    private CustomerService customerService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CustomerController controller = new CustomerController(customerService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void clerkCannotChangeCreditLevel() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("role", "CLERK");

        mockMvc.perform(put("/api/customers/1/credit-level")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"creditLevelId\":4}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        verifyNoInteractions(customerService);
    }

    @Test
    void adminCanChangeCreditLevel() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("role", "ADMIN");
        when(customerService.changeCreditLevel(1L, 4))
                .thenReturn(Map.of("customerId", 1L, "creditLevelId", 4));

        mockMvc.perform(put("/api/customers/1/credit-level")
                        .session(session)
                        .contentType("application/json")
                        .content("{\"creditLevelId\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.creditLevelId").value(4));
    }
}
