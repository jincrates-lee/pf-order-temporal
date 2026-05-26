package com.example.order.domain;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    @Override
    public Order create(Money amount) {
        Order order = new Order(UUID.randomUUID().toString(), amount, OrderStatus.PENDING);
        orders.put(order.id(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    @Override
    public Order requireById(String orderId) {
        return findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Override
    public Order updateStatus(String orderId, OrderStatus status) {
        return orders.compute(orderId, (id, current) -> {
            if (current == null) {
                throw new OrderNotFoundException(orderId);
            }
            return current.withStatus(status);
        });
    }
}
