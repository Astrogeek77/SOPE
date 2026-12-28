package com.sope.order;

public interface OrderState {

    String name();

    default OrderState onPaymentSuccess() {
        throw new IllegalStateException(
            "Payment not allowed in " + name()
        );
    }

    default OrderState ship() {
        throw new IllegalStateException(
            "Shipping not allowed in " + name()
        );
    }

    default OrderState cancel() {
        throw new IllegalStateException(
            "Cancellation not allowed in " + name()
        );
    }
}