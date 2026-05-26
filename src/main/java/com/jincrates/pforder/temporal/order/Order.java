package com.jincrates.pforder.temporal.order;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class Order {
    private final String id;
    private final String customerId;
    private final List<OrderItem> items;
    private final PaymentScenario paymentScenario;
    private final String workflowId;
    private final Instant createdAt;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    private String failureReason;

    private Order(
        String id,
        String customerId,
        List<OrderItem> items,
        PaymentScenario paymentScenario,
        String workflowId,
        Instant createdAt
    ) {
        this.id = id;
        this.customerId = customerId;
        this.items = List.copyOf(items);
        this.paymentScenario = paymentScenario;
        this.workflowId = workflowId;
        this.createdAt = createdAt;
        this.status = OrderStatus.PROCESSING;
        this.paymentStatus = PaymentStatus.PENDING;
    }

    public static Order create(String customerId, List<OrderItem> items, PaymentScenario paymentScenario) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("customerId must not be blank");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("items must not be empty");
        }
        String id = UUID.randomUUID().toString();
        return new Order(
            id,
            customerId,
            items,
            paymentScenario == null ? PaymentScenario.SUCCESS : paymentScenario,
            "order-" + id,
            Instant.now()
        );
    }

    public String id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    public List<OrderItem> items() {
        return items;
    }

    public PaymentScenario paymentScenario() {
        return paymentScenario;
    }

    public String workflowId() {
        return workflowId;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public OrderStatus status() {
        return status;
    }

    public PaymentStatus paymentStatus() {
        return paymentStatus;
    }

    public String failureReason() {
        return failureReason;
    }

    public long totalAmount() {
        return items.stream().mapToLong(OrderItem::subtotal).sum();
    }

    void approvePayment() {
        this.paymentStatus = PaymentStatus.APPROVED;
    }

    void complete() {
        this.status = OrderStatus.COMPLETED;
        this.paymentStatus = PaymentStatus.APPROVED;
        this.failureReason = null;
    }

    void markPaymentFailed(String reason) {
        this.paymentStatus = PaymentStatus.FAILED;
        this.failureReason = reason;
    }

    void cancel(String reason) {
        this.status = OrderStatus.CANCELLED;
        this.paymentStatus = PaymentStatus.FAILED;
        this.failureReason = reason;
    }
}
