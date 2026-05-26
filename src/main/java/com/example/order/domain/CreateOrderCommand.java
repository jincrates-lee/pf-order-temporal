package com.example.order.domain;

public record CreateOrderCommand(Money amount) {

    public CreateOrderCommand {
        if (amount == null) {
            throw new IllegalArgumentException("amount is required");
        }
    }
}
