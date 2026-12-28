package com.sope.order;

public class PaidState implements OrderState {

    @Override
    public String name() {
        return "PAID";
    }

    @Override
    public OrderState ship() {
        return new ShippedState();
    }
}