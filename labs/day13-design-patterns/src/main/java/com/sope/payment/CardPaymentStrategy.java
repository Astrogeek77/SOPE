package com.sope.payment;
import java.math.BigDecimal;

public class CardPaymentStrategy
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
            "SIM-CARD-" + orderId,
            "Simulated card payment successful"
        );
    }
}