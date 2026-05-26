package com.example.order.application;

import com.example.order.domain.Money;
import com.example.order.workflow.OrderWorkflow;
import com.example.order.workflow.OrderWorkflowRequest;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.springframework.stereotype.Component;

@Component
public class TemporalOrderWorkflowStarter implements OrderWorkflowStarter {
    private final WorkflowClient workflowClient;

    public TemporalOrderWorkflowStarter(WorkflowClient workflowClient) {
        this.workflowClient = workflowClient;
    }

    @Override
    public void start(String orderId, Money amount, String workflowId, String taskQueue) {
        OrderWorkflow workflow = workflowClient.newWorkflowStub(
                OrderWorkflow.class,
                WorkflowOptions.newBuilder()
                        .setWorkflowId(workflowId)
                        .setTaskQueue(taskQueue)
                        .build());

        WorkflowClient.start(workflow::process, new OrderWorkflowRequest(orderId, amount));
    }
}
