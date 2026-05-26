package com.jincrates.pforder.temporal.order;

import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);

    Optional<Order> findById(String orderId);

    void approvePayment(String orderId);

    void complete(String orderId);

    void markPaymentFailed(String orderId, String reason);

    void cancel(String orderId, String reason);
}
