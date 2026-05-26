package com.example.order.domain;

import java.util.Optional;

public interface OrderRepository {

    Order create(Money amount);

    Optional<Order> findById(String orderId);

    Order requireById(String orderId);

    Order updateStatus(String orderId, OrderStatus status);
}
