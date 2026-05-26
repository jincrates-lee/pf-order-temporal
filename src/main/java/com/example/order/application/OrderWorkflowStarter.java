package com.example.order.application;

import com.example.order.domain.Money;

public interface OrderWorkflowStarter {

    void start(String orderId, Money amount, String workflowId, String taskQueue);
}
