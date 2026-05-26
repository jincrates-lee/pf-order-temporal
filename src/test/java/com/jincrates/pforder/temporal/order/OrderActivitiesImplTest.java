package com.jincrates.pforder.temporal.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class OrderActivitiesImplTest {

    private final InMemoryOrderRepository orderRepository = new InMemoryOrderRepository();
    private final OrderActivitiesImpl activities = new OrderActivitiesImpl(orderRepository);

    @Test
    void transientPaymentFailsTwiceThenApprovesPayment() {
        Order order = orderRepository.save(Order.create(
            "customer-1",
            List.of(new OrderItem("sku-1", 1, 13000)),
            PaymentScenario.TRANSIENT_FAILURE
        ));
        OrderWorkflowRequest request = OrderWorkflowRequest.from(order);

        assertThatThrownBy(() -> activities.authorizePayment(request))
            .isInstanceOf(TransientPaymentException.class);
        assertThatThrownBy(() -> activities.authorizePayment(request))
            .isInstanceOf(TransientPaymentException.class);

        PaymentApproval approval = activities.authorizePayment(request);

        assertThat(approval.approved()).isTrue();
        assertThat(orderRepository.findById(order.id()).orElseThrow().paymentStatus())
            .isEqualTo(PaymentStatus.APPROVED);
    }

    @Test
    void permanentPaymentFailureCancelsOrderWithFailureReason() {
        Order order = orderRepository.save(Order.create(
            "customer-1",
            List.of(new OrderItem("sku-1", 1, 99000)),
            PaymentScenario.PERMANENT_FAILURE
        ));
        OrderWorkflowRequest request = OrderWorkflowRequest.from(order);

        assertThatThrownBy(() -> activities.authorizePayment(request))
            .isInstanceOf(PermanentPaymentException.class);

        activities.releaseReservation(request);
        activities.cancelOrder(request, "card declined permanently");

        Order cancelled = orderRepository.findById(order.id()).orElseThrow();
        assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(cancelled.paymentStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(cancelled.failureReason()).isEqualTo("card declined permanently");
    }
}
