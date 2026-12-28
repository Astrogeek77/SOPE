package com.sope.payment;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentDecoratorTest {

    @Test
    void delegatesOnceAndReturnsTheSameResult() {
        AtomicInteger calls = new AtomicInteger();
        PaymentResult expected =
            new PaymentResult(true, "PAY-1", "Confirmed");
        PaymentStrategy delegate = (id, amount) -> {
            calls.incrementAndGet();
            assertEquals("ORD-1", id);
            assertEquals(new BigDecimal("68500.00"), amount);
            return expected;
        };
        PaymentStrategy decorated =
            new LoggingPaymentDecorator(delegate);

        PaymentResult actual =
            decorated.pay("ORD-1", new BigDecimal("68500.00"));

        assertSame(expected, actual);
        assertEquals(1, calls.get());
    }

    @Test
    void propagatesTheOriginalDelegateException() {
        RuntimeException providerFailure =
            new RuntimeException("Provider unavailable");
        PaymentStrategy delegate = (id, amount) -> {
            throw providerFailure;
        };
        PaymentStrategy decorated =
            new LoggingPaymentDecorator(delegate);

        RuntimeException thrown = assertThrows(
            RuntimeException.class,
            () -> decorated.pay("ORD-2", new BigDecimal("1.00"))
        );

        assertSame(providerFailure, thrown);
    }
}
