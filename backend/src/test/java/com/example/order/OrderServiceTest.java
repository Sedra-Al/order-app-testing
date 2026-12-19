
package com.example.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private PaymentGateway gateway;

    @InjectMocks
    private OrderService service;
 


    @Test
    void checkout_validOrder_returnsPaidOrder() {
        when(gateway.charge("cust-1", 40.0)).thenReturn(true);

        Order order = service.checkout("cust-1", 2, 20.0);

        assertNotNull(order.getId());
        assertEquals("cust-1", order.getCustomerId());
        assertEquals(2, order.getQuantity());
        assertEquals(20.0, order.getUnitPrice());
        assertEquals(40.0, order.getTotal());
        assertEquals("PAID", order.getStatus());
        verify(gateway).charge("cust-1", 40.0);
    }

    @Test
    void checkout_declinedPayment_returnsFailedOrder() {
        when(gateway.charge("cust-2", 50.0)).thenReturn(false);

        Order order = service.checkout("cust-2", 5, 10.0);

        assertEquals("FAILED", order.getStatus());
        assertEquals(50.0, order.getTotal());
        verify(gateway).charge("cust-2", 50.0);
    }

    @Test
    void checkout_missingCustomerId_throwsExceptionAndSkipsGateway() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(null, 2, 10.0));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("   ", 2, 10.0));

        verifyNoInteractions(gateway);
    }

    @Test
    void checkout_zeroOrNegativeQuantity_throwsExceptionAndSkipsGateway() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("cust-1", 0, 10.0));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("cust-1", -3, 10.0));

        verifyNoInteractions(gateway);
    }

    @Test
    void checkout_zeroOrNegativeUnitPrice_throwsExceptionAndSkipsGateway() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("cust-1", 2, 0.0));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("cust-1", 2, -5.0));

        verifyNoInteractions(gateway);
    }

    @Test
    void checkout_subtotalExactly100_doesNotApplyDiscount() {
        when(gateway.charge("cust-1", 100.0)).thenReturn(true);

        Order order = service.checkout("cust-1", 5, 20.0);

        assertEquals(100.0, order.getTotal());
        verify(gateway).charge("cust-1", 100.0);
    }

    @Test
    void checkout_subtotalAbove100_applies10PercentDiscount() {
        when(gateway.charge("cust-1", 99.0)).thenReturn(true);

        Order order = service.checkout("cust-1", 11, 10.0);

        assertEquals(99.0, order.getTotal());
        verify(gateway).charge("cust-1", 99.0);
    }
}