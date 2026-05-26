package com.jincrates.pforder.temporal.order;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    @Override
    public Order save(Order order) {
        orders.put(order.id(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    @Override
    public void approvePayment(String orderId) {
        mutate(orderId, Order::approvePayment);
    }

    @Override
    public void complete(String orderId) {
        mutate(orderId, Order::complete);
    }

    @Override
    public void markPaymentFailed(String orderId, String reason) {
        mutate(orderId, order -> order.markPaymentFailed(reason));
    }

    @Override
    public void cancel(String orderId, String reason) {
        mutate(orderId, order -> order.cancel(reason));
    }

    private void mutate(String orderId, java.util.function.Consumer<Order> mutation) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException(orderId);
        }
        synchronized (order) {
            mutation.accept(order);
        }
    }
}
