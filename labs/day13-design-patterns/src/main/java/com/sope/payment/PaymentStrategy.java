package com.sope.payment;

import java.math.BigDecimal;

public interface PaymentStrategy {

    PaymentResult pay(
        String orderId,
        BigDecimal amount
    );
}