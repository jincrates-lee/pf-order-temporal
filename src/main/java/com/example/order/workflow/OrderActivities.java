package com.example.order.workflow;

import com.example.order.domain.Money;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface OrderActivities {

    @ActivityMethod
    void validateOrder(String orderId);

    @ActivityMethod
    PaymentApproval authorizePayment(String orderId, Money amount);

    @ActivityMethod
    OrderWorkflowResult confirmOrder(String orderId, PaymentApproval approval);
}
