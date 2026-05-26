package com.jincrates.pforder.temporal.order;

import com.jincrates.pforder.temporal.TemporalProperties;
import io.temporal.client.WorkflowClient;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "app.temporal.worker", name = "enabled", havingValue = "true", matchIfMissing = true)
class TemporalWorkerConfiguration {

    @Bean(destroyMethod = "shutdown")
    WorkerFactory workerFactory(
        WorkflowClient workflowClient,
        TemporalProperties temporalProperties,
        OrderActivities orderActivities
    ) {
        WorkerFactory factory = WorkerFactory.newInstance(workflowClient);
        Worker worker = factory.newWorker(temporalProperties.taskQueue());
        worker.registerWorkflowImplementationTypes(OrderWorkflowImpl.class);
        worker.registerActivitiesImplementations(orderActivities);
        factory.start();
        return factory;
    }
}
