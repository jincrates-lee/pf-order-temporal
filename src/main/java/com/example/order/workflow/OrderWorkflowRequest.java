package com.example.order.workflow;

import com.example.order.domain.Money;

public record OrderWorkflowRequest(String orderId, Money amount) {

    public OrderWorkflowRequest {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId is required");
        }
        if (amount == null) {
            throw new IllegalArgumentException("amount is required");
        }
    }
}
