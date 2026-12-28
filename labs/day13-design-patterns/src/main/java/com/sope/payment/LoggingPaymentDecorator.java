package com.sope.payment;

import java.math.BigDecimal;
import java.util.logging.Logger;

public class LoggingPaymentDecorator
        implements PaymentStrategy {

    private static final Logger LOG =
        Logger.getLogger(
            LoggingPaymentDecorator.class.getName()
        );

    private final PaymentStrategy delegate;

    public LoggingPaymentDecorator(
            PaymentStrategy delegate) {
        this.delegate = delegate;
    }

    @Override
    public PaymentResult pay(
            String orderId,
            BigDecimal amount) {

        long start = System.nanoTime();

        LOG.info("Payment started: " + orderId);

        try {
            PaymentResult result =
                delegate.pay(orderId, amount);

            LOG.info("Successful: "
                + result.successful());

            return result;

        } finally {
            long elapsed = System.nanoTime() - start;

            LOG.info("Elapsed ns: " + elapsed);
        }
    }
}