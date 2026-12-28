package com.sope.payment;

public record PaymentResult(
    boolean successful,
    String reference,
    String message
) {}