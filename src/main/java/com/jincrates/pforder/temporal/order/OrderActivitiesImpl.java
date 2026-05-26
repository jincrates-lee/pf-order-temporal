package com.jincrates.pforder.temporal.order;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

@Component
public class OrderActivitiesImpl implements OrderActivities {
    private static final String PERMANENT_FAILURE_REASON = "card declined permanently";

    private final OrderRepository orderRepository;
    private final Map<String, AtomicInteger> transientAttempts = new ConcurrentHashMap<>();

    public OrderActivitiesImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public void reserveOrder(OrderWorkflowRequest request) {
        orderRepository.findById(request.orderId()).orElseThrow(() -> new OrderNotFoundException(request.orderId()));
    }

    @Override
    public PaymentApproval authorizePayment(OrderWorkflowRequest request) {
        if (request.paymentScenario() == PaymentScenario.PERMANENT_FAILURE) {
            orderRepository.markPaymentFailed(request.orderId(), PERMANENT_FAILURE_REASON);
            throw new PermanentPaymentException(PERMANENT_FAILURE_REASON);
        }
        if (request.paymentScenario() == PaymentScenario.TRANSIENT_FAILURE) {
            int attempt = transientAttempts
                .computeIfAbsent(request.orderId(), ignored -> new AtomicInteger())
                .incrementAndGet();
            if (attempt < 3) {
                throw new TransientPaymentException("temporary payment gateway failure on attempt " + attempt);
            }
        }
        orderRepository.approvePayment(request.orderId());
        return PaymentApproval.approved("payment approved");
    }

    @Override
    public void confirmOrder(OrderWorkflowRequest request) {
        orderRepository.complete(request.orderId());
    }

    @Override
    public void releaseReservation(OrderWorkflowRequest request) {
        orderRepository.findById(request.orderId()).orElseThrow(() -> new OrderNotFoundException(request.orderId()));
    }

    @Override
    public void cancelOrder(OrderWorkflowRequest request, String reason) {
        orderRepository.cancel(request.orderId(), reason);
    }
}
