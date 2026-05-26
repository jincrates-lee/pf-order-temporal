package com.jincrates.pforder.temporal.order;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderWorkflowStarter workflowStarter;

    public OrderService(OrderRepository orderRepository, OrderWorkflowStarter workflowStarter) {
        this.orderRepository = orderRepository;
        this.workflowStarter = workflowStarter;
    }

    public OrderResponse createOrder(CreateOrderCommand command) {
        List<OrderItem> items = command.items() == null
            ? List.of()
            : command.items().stream().map(CreateOrderItemCommand::toOrderItem).toList();
        Order order = orderRepository.save(Order.create(command.customerId(), items, command.paymentScenario()));
        workflowStarter.start(OrderWorkflowRequest.from(order));
        return OrderResponse.from(order);
    }

    public OrderResponse getOrder(String orderId) {
        return orderRepository.findById(orderId)
            .map(OrderResponse::from)
            .orElseThrow(() -> new OrderNotFoundException(orderId));
    }
}
