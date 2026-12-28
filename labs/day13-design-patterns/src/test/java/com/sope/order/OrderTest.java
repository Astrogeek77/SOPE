package com.sope.order;

import com.sope.payment.PaymentResult;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    @Test
    void rejectsShippingAnUnpaidOrder() {
        Order order = createOrder("ORD-1");

        assertThrows(IllegalStateException.class, order::ship);
        assertEquals("CREATED", order.getStatus());
    }

    @Test
    void shipsAPaidOrder() {
        Order order = createOrder("ORD-2");
        order.confirmPayment(
            new PaymentResult(true, "PAY-2", "Payment confirmed")
        );

        order.ship();

        assertEquals("SHIPPED", order.getStatus());
    }

    @Test
    void cancelsACreatedOrder() {
        Order order = createOrder("ORD-3");

        order.cancel();

        assertEquals("CANCELLED", order.getStatus());
    }

    private Order createOrder(String id) {
        return new Order(id, new BigDecimal("68500.00"));
    }
}
