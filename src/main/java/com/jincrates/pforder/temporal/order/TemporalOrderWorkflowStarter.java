package com.jincrates.pforder.temporal.order;

import com.jincrates.pforder.temporal.TemporalProperties;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.springframework.stereotype.Component;

@Component
class TemporalOrderWorkflowStarter implements OrderWorkflowStarter {
    private final WorkflowClient workflowClient;
    private final TemporalProperties temporalProperties;

    TemporalOrderWorkflowStarter(WorkflowClient workflowClient, TemporalProperties temporalProperties) {
        this.workflowClient = workflowClient;
        this.temporalProperties = temporalProperties;
    }

    @Override
    public void start(OrderWorkflowRequest request) {
        WorkflowOptions options = WorkflowOptions.newBuilder()
            .setWorkflowId(request.workflowId())
            .setTaskQueue(temporalProperties.taskQueue())
            .build();
        OrderWorkflow workflow = workflowClient.newWorkflowStub(OrderWorkflow.class, options);
        WorkflowClient.start(workflow::process, request);
    }
}
