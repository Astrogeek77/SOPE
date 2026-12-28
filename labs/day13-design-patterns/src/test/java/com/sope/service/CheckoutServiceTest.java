package com.sope.service;

import com.sope.order.Order;
import com.sope.payment.CardPaymentStrategy;
import com.sope.payment.PaymentResult;
import com.sope.payment.PaymentStrategy;
import com.sope.payment.UpiPaymentStrategy;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckoutServiceTest {

    private static final BigDecimal HISTORICAL_TOTAL =
        new BigDecimal("68500.00");

    private final CheckoutService checkoutService = new CheckoutService();

    @Test
    void successfulUpiPaymentMarksOrderPaid() {
        Order order = createOrder("ORD-UPI");

        PaymentResult result =
            checkoutService.checkout(order, new UpiPaymentStrategy());

        assertTrue(result.successful());
        assertEquals("PAID", order.getStatus());
    }

    @Test
    void successfulCardPaymentMarksOrderPaid() {
        Order order = createOrder("ORD-CARD");

        PaymentResult result =
            checkoutService.checkout(order, new CardPaymentStrategy());

        assertTrue(result.successful());
        assertEquals("PAID", order.getStatus());
    }

    @Test
    void declinedPaymentLeavesOrderCreated() {
        Order order = createOrder("ORD-DECLINED");
        PaymentStrategy declined =
            (id, amount) -> new PaymentResult(
                false, "PAY-DECLINED", "Payment declined");

        PaymentResult result = checkoutService.checkout(order, declined);

        assertFalse(result.successful());
        assertEquals("CREATED", order.getStatus());
    }

    @Test
    void providerExceptionPropagatesAndLeavesOrderCreated() {
        Order order = createOrder("ORD-ERROR");
        RuntimeException providerFailure =
            new RuntimeException("Provider unavailable");
        PaymentStrategy failingProvider = (id, amount) -> {
            throw providerFailure;
        };

        RuntimeException thrown = assertThrows(
            RuntimeException.class,
            () -> checkoutService.checkout(order, failingProvider)
        );

        assertSame(providerFailure, thrown);
        assertEquals("CREATED", order.getStatus());
    }

    @Test
    void repeatedCheckoutIsRejectedBeforeCallingProviderAgain() {
        Order order = createOrder("ORD-REPEAT");
        AtomicInteger providerCalls = new AtomicInteger();
        PaymentStrategy provider = (id, amount) -> {
            providerCalls.incrementAndGet();
            return new PaymentResult(true, "PAY-REPEAT", "Confirmed");
        };

        checkoutService.checkout(order, provider);

        assertThrows(
            IllegalStateException.class,
            () -> checkoutService.checkout(order, provider)
        );

        assertEquals(1, providerCalls.get());
        assertEquals("PAID", order.getStatus());
    }

    @Test
    void checkoutOfCancelledOrderIsRejectedBeforeCallingProvider() {
        Order order = createOrder("ORD-CANCELLED");
        order.cancel();
        AtomicInteger providerCalls = new AtomicInteger();
        PaymentStrategy provider = (id, amount) -> {
            providerCalls.incrementAndGet();
            return new PaymentResult(true, "PAY-CANCELLED", "Confirmed");
        };

        assertThrows(
            IllegalStateException.class,
            () -> checkoutService.checkout(order, provider)
        );

        assertEquals(0, providerCalls.get());
        assertEquals("CANCELLED", order.getStatus());
    }

    @Test
    void historicalTotalRemainsUnchangedAfterCheckout() {
        Order order = createOrder("ORD-HISTORICAL");
        PaymentStrategy provider = (id, amount) -> {
            assertEquals(HISTORICAL_TOTAL, amount);
            return new PaymentResult(true, "PAY-HISTORICAL", "Confirmed");
        };

        checkoutService.checkout(order, provider);

        assertEquals(HISTORICAL_TOTAL, order.getTotal());
    }

    private Order createOrder(String id) {
        return new Order(id, HISTORICAL_TOTAL);
    }
}
