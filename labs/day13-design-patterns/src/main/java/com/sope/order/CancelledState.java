package com.sope.order;     


public class CancelledState implements OrderState {

    @Override
    public String name() {
        return "CANCELLED";
    }   
    
}
