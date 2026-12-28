package com.sope;

import java.math.BigDecimal;
import com.sope.service.CheckoutService;
import com.sope.payment.PaymentResult;
import com.sope.payment.PaymentStrategy;
import com.sope.payment.UpiPaymentStrategy;
import com.sope.payment.LoggingPaymentDecorator;
import com.sope.order.Order;

public class Main {
    public static void main(String[] args) {
        Order order = new Order(
                "ORD-1001",
                new BigDecimal("68500.00")
        );

        PaymentStrategy payment =
                new LoggingPaymentDecorator(
                        new UpiPaymentStrategy()
                );

        CheckoutService checkout = new CheckoutService();

        PaymentResult result = checkout.checkout(order, payment);

        System.out.println(order.getStatus());
    }
}
