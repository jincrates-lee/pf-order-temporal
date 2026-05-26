package com.example.order.temporal;

import com.example.order.workflow.OrderActivities;
import com.example.order.workflow.OrderWorkflowImpl;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class TemporalWorkerStarter implements ApplicationRunner {
    private final WorkerFactory workerFactory;
    private final OrderActivities orderActivities;
    private final TemporalProperties properties;

    public TemporalWorkerStarter(WorkerFactory workerFactory, OrderActivities orderActivities, TemporalProperties properties) {
        this.workerFactory = workerFactory;
        this.orderActivities = orderActivities;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        Worker worker = workerFactory.newWorker(properties.taskQueue());
        worker.registerWorkflowImplementationTypes(OrderWorkflowImpl.class);
        worker.registerActivitiesImplementations(orderActivities);
        workerFactory.start();
    }

    @PreDestroy
    public void shutdown() {
        workerFactory.shutdown();
    }
}
