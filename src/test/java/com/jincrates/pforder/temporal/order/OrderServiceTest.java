package com.jincrates.pforder.temporal.order;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class OrderServiceTest {

    private final InMemoryOrderRepository orderRepository = new InMemoryOrderRepository();
    private final RecordingOrderWorkflowStarter workflowStarter = new RecordingOrderWorkflowStarter();
    private final OrderService orderService = new OrderService(orderRepository, workflowStarter);

    @Test
    void createsOrderAndStartsWorkflowWithDeterministicWorkflowId() {
        OrderResponse response = orderService.createOrder(new CreateOrderCommand(
            "customer-1",
            List.of(new CreateOrderItemCommand("sku-1", 2, 13000)),
            PaymentScenario.TRANSIENT_FAILURE
        ));

        assertThat(response.orderId()).isNotBlank();
        assertThat(response.workflowId()).isEqualTo("order-" + response.orderId());
        assertThat(response.status()).isEqualTo(OrderStatus.PROCESSING);
        assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(response.paymentScenario()).isEqualTo(PaymentScenario.TRANSIENT_FAILURE);
        assertThat(response.totalAmount()).isEqualTo(26000);
        assertThat(workflowStarter.startedRequest().orderId()).isEqualTo(response.orderId());
        assertThat(workflowStarter.startedRequest().paymentScenario()).isEqualTo(PaymentScenario.TRANSIENT_FAILURE);
    }

    @Test
    void returnsCurrentOrderStatusIncludingFailureReason() {
        OrderResponse created = orderService.createOrder(new CreateOrderCommand(
            "customer-2",
            List.of(new CreateOrderItemCommand("sku-2", 1, 99000)),
            PaymentScenario.PERMANENT_FAILURE
        ));
        orderRepository.markPaymentFailed(created.orderId(), "card declined permanently");
        orderRepository.cancel(created.orderId(), "card declined permanently");

        OrderResponse response = orderService.getOrder(created.orderId());

        assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(response.failureReason()).isEqualTo("card declined permanently");
    }

    private static final class RecordingOrderWorkflowStarter implements OrderWorkflowStarter {
        private OrderWorkflowRequest startedRequest;

        @Override
        public void start(OrderWorkflowRequest request) {
            this.startedRequest = request;
        }

        OrderWorkflowRequest startedRequest() {
            return startedRequest;
        }
    }
}
