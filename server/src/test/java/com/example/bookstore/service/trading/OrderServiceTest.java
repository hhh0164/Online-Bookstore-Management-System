package com.example.bookstore.service.trading;

import com.example.bookstore.dao.trading.OrderDao;
import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.support.ProcedureSupport;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderDao orderDao;

    @Mock
    private ProcedureSupport procedures;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderDao, procedures, new ObjectMapper());
    }

    @Test
    void rejectsEmptyOrderBeforeCallingProcedure() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.placeOrder(1, "地址", "联系人", "电话", List.of()));
        assertEquals("BAD_REQUEST", ex.getCode());
        verifyNoInteractions(procedures);
    }

    @Test
    void shipsOrderAndReturnsUpdatedStatus() throws Exception {
        when(procedures.shipOrder(1L, 2L, "顺丰", "SF1")).thenReturn(5L);
        when(orderDao.findHeader(1L)).thenReturn(Optional.of(Map.of(
                "orderId", 1L, "status", "SHIPPED", "paymentStatus", "PAID")));
        when(orderDao.findItems(1L)).thenReturn(List.of());
        when(orderDao.findShipments(1L)).thenReturn(List.of());

        Map<String, Object> result = orderService.ship(1L, 2L, "顺丰", "SF1");

        assertEquals(5L, result.get("shipmentId"));
        assertEquals("SHIPPED", result.get("orderStatus"));
        assertEquals("PAID", result.get("paymentStatus"));
    }

    @Test
    void cancelsCreatedOrder() {
        when(orderDao.findHeader(1L)).thenReturn(Optional.of(Map.of(
                "orderId", 1L, "status", "CREATED")));
        when(orderDao.findItems(1L)).thenReturn(List.of());
        when(orderDao.findShipments(1L)).thenReturn(List.of());

        orderService.cancel(1L);

        verify(procedures).cancelOrder(1L);
    }

    @Test
    void rejectsCancellingShippedOrder() {
        when(orderDao.findHeader(1L)).thenReturn(Optional.of(Map.of(
                "orderId", 1L, "status", "SHIPPED")));
        when(orderDao.findItems(1L)).thenReturn(List.of());
        when(orderDao.findShipments(1L)).thenReturn(List.of());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.cancel(1L));
        assertEquals("ORDER_NOT_SHIPPABLE", ex.getCode());
        verify(procedures, never()).cancelOrder(1L);
    }

    @Test
    void sendsBookIdAndQuantityJsonToProcedure() throws Exception {
        when(procedures.placeOrder(eq(1L), eq("地址"), eq("联系人"), eq("电话"), anyString()))
                .thenReturn(9L);

        long orderId = orderService.placeOrder(
                1, "地址", "联系人", "电话",
                List.of(new OrderService.OrderLine(2, 3)));

        assertEquals(9L, orderId);
        ArgumentCaptor<String> json = ArgumentCaptor.forClass(String.class);
        verify(procedures).placeOrder(eq(1L), eq("地址"), eq("联系人"), eq("电话"), json.capture());
        assertTrue(json.getValue().contains("\"book_id\":2"));
        assertTrue(json.getValue().contains("\"quantity\":3"));
    }
}
