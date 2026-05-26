package com.jincrates.pforder.temporal.order;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface OrderActivities {
    @ActivityMethod
    void reserveOrder(OrderWorkflowRequest request);

    @ActivityMethod
    PaymentApproval authorizePayment(OrderWorkflowRequest request);

    @ActivityMethod
    void confirmOrder(OrderWorkflowRequest request);

    @ActivityMethod
    void releaseReservation(OrderWorkflowRequest request);

    @ActivityMethod
    void cancelOrder(OrderWorkflowRequest request, String reason);
}
