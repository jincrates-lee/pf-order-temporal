package com.jincrates.pforder.temporal.order;

import java.time.Instant;
import java.util.List;

public record OrderResponse(
    String orderId,
    String customerId,
    String workflowId,
    OrderStatus status,
    PaymentStatus paymentStatus,
    PaymentScenario paymentScenario,
    String failureReason,
    long totalAmount,
    List<OrderItemResponse> items,
    Instant createdAt
) {
    static OrderResponse from(Order order) {
        return new OrderResponse(
            order.id(),
            order.customerId(),
            order.workflowId(),
            order.status(),
            order.paymentStatus(),
            order.paymentScenario(),
            order.failureReason(),
            order.totalAmount(),
            order.items().stream().map(OrderItemResponse::from).toList(),
            order.createdAt()
        );
    }
}
