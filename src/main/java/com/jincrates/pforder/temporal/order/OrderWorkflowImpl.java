package com.jincrates.pforder.temporal.order;

import io.temporal.failure.ActivityFailure;
import io.temporal.workflow.Workflow;

public class OrderWorkflowImpl implements OrderWorkflow {
    private final OrderActivities activities = Workflow.newActivityStub(
        OrderActivities.class,
        OrderWorkflowActivityOptions.create()
    );

    @Override
    public void process(OrderWorkflowRequest request) {
        try {
            activities.reserveOrder(request);
            activities.authorizePayment(request);
            activities.confirmOrder(request);
        } catch (ActivityFailure failure) {
            activities.releaseReservation(request);
            activities.cancelOrder(request, failureReason(failure));
            throw failure;
        }
    }

    private String failureReason(ActivityFailure failure) {
        Throwable cause = failure.getCause();
        if (cause != null && cause.getMessage() != null) {
            return cause.getMessage();
        }
        return failure.getMessage();
    }
}
