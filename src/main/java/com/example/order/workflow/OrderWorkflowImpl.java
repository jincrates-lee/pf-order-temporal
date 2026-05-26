package com.example.order.workflow;

import io.temporal.workflow.Workflow;

public class OrderWorkflowImpl implements OrderWorkflow {
    private final OrderActivities activities = Workflow.newActivityStub(
            OrderActivities.class,
            OrderWorkflowActivityOptions.defaults());

    @Override
    public OrderWorkflowResult process(OrderWorkflowRequest request) {
        activities.validateOrder(request.orderId());
        PaymentApproval approval = activities.authorizePayment(request.orderId(), request.amount());
        return activities.confirmOrder(request.orderId(), approval);
    }
}
