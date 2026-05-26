package com.jincrates.pforder.temporal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.temporal")
public record TemporalProperties(String target, String namespace, String taskQueue) {

    private static final String DEFAULT_TARGET = "127.0.0.1:7233";
    private static final String DEFAULT_NAMESPACE = "default";
    private static final String DEFAULT_TASK_QUEUE = "order-task-queue";

    public TemporalProperties {
        target = defaultIfBlank(target, DEFAULT_TARGET);
        namespace = defaultIfBlank(namespace, DEFAULT_NAMESPACE);
        taskQueue = defaultIfBlank(taskQueue, DEFAULT_TASK_QUEUE);
    }

    private static String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
