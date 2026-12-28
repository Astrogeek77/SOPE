package com.sope.order;

public class ShippedState implements OrderState {

    @Override
    public String name() {
        return "SHIPPED";
    }
}