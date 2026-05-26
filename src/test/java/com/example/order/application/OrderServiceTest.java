package com.example.order.application;

import com.example.order.domain.CreateOrderCommand;
import com.example.order.domain.InMemoryOrderRepository;
import com.example.order.domain.Money;
import com.example.order.domain.Order;
import com.example.order.domain.OrderStatus;
import com.example.order.temporal.TemporalProperties;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderServiceTest {

    @Test
    void createOrderPersistsPendingOrderAndStartsWorkflowWithStableIdentity() {
        InMemoryOrderRepository orders = new InMemoryOrderRepository();
        RecordingWorkflowStarter workflows = new RecordingWorkflowStarter();
        OrderService service = new OrderService(orders, workflows, new TemporalProperties(null, null, null));

        Order created = service.createOrder(new CreateOrderCommand(new Money(new BigDecimal("19000"), "KRW")));

        assertThat(created.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(orders.findById(created.id())).contains(created);
        assertThat(workflows.orderId).isEqualTo(created.id());
        assertThat(workflows.workflowId).isEqualTo("order-" + created.id());
        assertThat(workflows.taskQueue).isEqualTo("ORDER_TASK_QUEUE");
    }

    @Test
    void createOrderUsesConfiguredTaskQueue() {
        InMemoryOrderRepository orders = new InMemoryOrderRepository();
        RecordingWorkflowStarter workflows = new RecordingWorkflowStarter();
        OrderService service = new OrderService(
                orders,
                workflows,
                new TemporalProperties("localhost:7233", "default", "CUSTOM_ORDER_QUEUE"));

        service.createOrder(new CreateOrderCommand(new Money(new BigDecimal("12000"), "KRW")));

        assertThat(workflows.taskQueue).isEqualTo("CUSTOM_ORDER_QUEUE");
    }

    private static class RecordingWorkflowStarter implements OrderWorkflowStarter {
        private String orderId;
        private String workflowId;
        private String taskQueue;

        @Override
        public void start(String orderId, Money amount, String workflowId, String taskQueue) {
            this.orderId = orderId;
            this.workflowId = workflowId;
            this.taskQueue = taskQueue;
        }
    }
}
