package com.example.order.application;

import com.example.order.domain.CreateOrderCommand;
import com.example.order.domain.Money;
import com.example.order.domain.Order;
import com.example.order.domain.OrderRepository;
import com.example.order.temporal.TemporalProperties;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final OrderWorkflowStarter workflows;
    private final TemporalProperties temporalProperties;

    public OrderService(OrderRepository orders, OrderWorkflowStarter workflows, TemporalProperties temporalProperties) {
        this.orders = orders;
        this.workflows = workflows;
        this.temporalProperties = temporalProperties;
    }

    public Order createOrder(CreateOrderCommand command) {
        Order order = orders.create(command.amount());
        String workflowId = "order-" + order.id();
        workflows.start(order.id(), order.amount(), workflowId, temporalProperties.taskQueue());
        return order;
    }

    public Order getOrder(String orderId) {
        return orders.requireById(orderId);
    }
}
