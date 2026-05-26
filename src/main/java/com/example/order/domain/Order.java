package com.example.order.domain;

public record Order(String id, Money amount, OrderStatus status) {

    public Order {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id is required");
        }
        if (amount == null) {
            throw new IllegalArgumentException("amount is required");
        }
        if (status == null) {
            throw new IllegalArgumentException("status is required");
        }
    }

    public Order withStatus(OrderStatus nextStatus) {
        return new Order(id, amount, nextStatus);
    }
}
