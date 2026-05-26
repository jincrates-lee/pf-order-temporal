package com.example.order.workflow;

public record PaymentApproval(String approvalId) {

    public PaymentApproval {
        if (approvalId == null || approvalId.isBlank()) {
            throw new IllegalArgumentException("approvalId is required");
        }
    }
}
