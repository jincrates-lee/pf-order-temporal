package com.example.order.workflow;

import com.example.order.domain.Money;
import com.example.order.domain.Order;
import com.example.order.domain.OrderRepository;
import com.example.order.domain.OrderStatus;
import org.springframework.stereotype.Component;

@Component
public class OrderActivitiesImpl implements OrderActivities {
    private final OrderRepository orders;

    public OrderActivitiesImpl(OrderRepository orders) {
        this.orders = orders;
    }

    @Override
    public void validateOrder(String orderId) {
        Order order = orders.requireById(orderId);
        if (order.status() != OrderStatus.PENDING) {
            throw new IllegalStateException("Order must be PENDING before validation: " + orderId);
        }
        orders.updateStatus(orderId, OrderStatus.VALIDATED);
    }

    @Override
    public PaymentApproval authorizePayment(String orderId, Money amount) {
        Order order = orders.requireById(orderId);
        if (order.status() != OrderStatus.VALIDATED) {
            throw new IllegalStateException("Order must be VALIDATED before payment: " + orderId);
        }
        orders.updateStatus(orderId, OrderStatus.PAYMENT_APPROVED);
        return new PaymentApproval("payment-" + orderId);
    }

    @Override
    public OrderWorkflowResult confirmOrder(String orderId, PaymentApproval approval) {
        if (approval == null || approval.approvalId() == null || approval.approvalId().isBlank()) {
            throw new IllegalArgumentException("payment approval is required");
        }
        orders.updateStatus(orderId, OrderStatus.COMPLETED);
        return new OrderWorkflowResult(orderId, OrderStatus.COMPLETED, approval.approvalId());
    }
}
