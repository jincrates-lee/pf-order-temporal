package com.example.order.workflow;

import com.example.order.domain.Money;
import com.example.order.domain.OrderStatus;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.testing.TestWorkflowEnvironment;
import io.temporal.worker.Worker;
import java.math.BigDecimal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderWorkflowTest {
    private TestWorkflowEnvironment environment;

    @AfterEach
    void tearDown() {
        if (environment != null) {
            environment.close();
        }
    }

    @Test
    void workflowValidatesOrderAuthorizesPaymentAndConfirmsOrder() {
        environment = TestWorkflowEnvironment.newInstance();
        Worker worker = environment.newWorker(OrderWorkflowConstants.TASK_QUEUE);
        worker.registerWorkflowImplementationTypes(OrderWorkflowImpl.class);
        worker.registerActivitiesImplementations(new SuccessfulActivities());
        environment.start();

        WorkflowClient client = environment.getWorkflowClient();
        OrderWorkflow workflow = client.newWorkflowStub(
                OrderWorkflow.class,
                WorkflowOptions.newBuilder()
                        .setTaskQueue(OrderWorkflowConstants.TASK_QUEUE)
                        .setWorkflowId("order-order-123")
                        .build());

        OrderWorkflowResult result = workflow.process(new OrderWorkflowRequest(
                "order-123",
                new Money(new BigDecimal("30000"), "KRW")));

        assertThat(result.orderId()).isEqualTo("order-123");
        assertThat(result.status()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(result.paymentApprovalId()).isEqualTo("payment-order-123");
    }

    private static class SuccessfulActivities implements OrderActivities {
        @Override
        public void validateOrder(String orderId) {
        }

        @Override
        public PaymentApproval authorizePayment(String orderId, Money amount) {
            return new PaymentApproval("payment-" + orderId);
        }

        @Override
        public OrderWorkflowResult confirmOrder(String orderId, PaymentApproval approval) {
            return new OrderWorkflowResult(orderId, OrderStatus.COMPLETED, approval.approvalId());
        }
    }
}
