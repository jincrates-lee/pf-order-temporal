package com.jincrates.pforder.temporal.order;

import java.util.List;

public record OrderWorkflowRequest(
    String orderId,
    String workflowId,
    PaymentScenario paymentScenario,
    long totalAmount,
    List<OrderItem> items
) {
    public static OrderWorkflowRequest from(Order order) {
        return new OrderWorkflowRequest(
            order.id(),
            order.workflowId(),
            order.paymentScenario(),
            order.totalAmount(),
            order.items()
        );
    }
}
