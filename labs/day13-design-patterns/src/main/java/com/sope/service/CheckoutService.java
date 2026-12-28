package com.sope.service;

import com.sope.order.Order;
import com.sope.payment.PaymentResult;
import com.sope.payment.PaymentStrategy;

public class CheckoutService {

    public PaymentResult checkout(
            Order order,
            PaymentStrategy payment) {

        synchronized (order) {

            if (!"CREATED".equals(order.getStatus())) {
                throw new IllegalStateException(
                    "Order cannot be paid"
                );
            }

            PaymentResult result = payment.pay(
                order.getId(),
                order.getTotal()
            );

            order.confirmPayment(result);

            return result;
        }
    }
}