package com.sope.order;

public class CreatedState implements OrderState {

    @Override
    public String name() {
        return "CREATED";
    }

    @Override
    public OrderState onPaymentSuccess() {
        return new PaidState();
    }

    @Override
    public OrderState cancel() {
        return new CancelledState();
    }
}