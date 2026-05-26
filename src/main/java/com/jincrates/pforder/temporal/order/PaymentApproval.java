package com.jincrates.pforder.temporal.order;

public record PaymentApproval(boolean approved, String message) {
    public static PaymentApproval approved(String message) {
        return new PaymentApproval(true, message);
    }
}
