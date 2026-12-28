package com.sope.order;

import java.math.BigDecimal;
import com.sope.payment.PaymentResult;

public class Order {

    private final String id;
    private final BigDecimal total;

    private OrderState state =
        new CreatedState();

    public Order(String id, BigDecimal total) {

        if (total.signum() <= 0) {
            throw new IllegalArgumentException(
                "Invalid order total"
            );
        }

        this.id = id;
        this.total = total;
    }

    public String getId() {
        return id;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getStatus() {
        return state.name();
    }

    public void confirmPayment(PaymentResult paymentResult) {
        if (paymentResult.successful()) {
            markPaid();
        }
    }

    private void markPaid() {
        state = state.onPaymentSuccess();
    }

    public void ship() {
        state = state.ship();
    }

    public void cancel() {
        state = state.cancel();
    }
}