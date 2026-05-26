package com.example.order.workflow;

import com.example.order.domain.OrderStatus;

public record OrderWorkflowResult(String orderId, OrderStatus status, String paymentApprovalId) {
}
