package com.example.order.interfaces;

import com.example.order.domain.Order;
import com.example.order.domain.OrderStatus;
import java.math.BigDecimal;

public record OrderResponse(String id, BigDecimal amount, String currency, OrderStatus status) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.id(),
                order.amount().amount(),
                order.amount().currency(),
                order.status());
    }
}
