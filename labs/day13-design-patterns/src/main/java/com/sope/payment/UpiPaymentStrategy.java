package com.sope.payment;

import java.math.BigDecimal;

public class UpiPaymentStrategy
        implements PaymentStrategy {

    @Override
    public PaymentResult pay(
            String orderId,
            BigDecimal amount) {

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive"
            );
        }

        return new PaymentResult(
            true,
            "SIM-UPI-" + orderId,
            "Simulated UPI payment successful"
        );
    }
}