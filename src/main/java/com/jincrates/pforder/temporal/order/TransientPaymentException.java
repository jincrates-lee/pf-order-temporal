package com.jincrates.pforder.temporal.order;

public class TransientPaymentException extends RuntimeException {
    public TransientPaymentException(String message) {
        super(message);
    }
}
