package com.example.order.temporal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.temporal")
public record TemporalProperties(String target, String namespace, String taskQueue) {

    public TemporalProperties {
        target = target == null || target.isBlank() ? "localhost:7233" : target;
        namespace = namespace == null || namespace.isBlank() ? "default" : namespace;
        taskQueue = taskQueue == null || taskQueue.isBlank() ? "ORDER_TASK_QUEUE" : taskQueue;
    }
}
