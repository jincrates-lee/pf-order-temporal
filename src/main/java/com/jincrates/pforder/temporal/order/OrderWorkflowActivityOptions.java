package com.jincrates.pforder.temporal.order;

import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import java.time.Duration;

final class OrderWorkflowActivityOptions {
    private OrderWorkflowActivityOptions() {
    }

    static ActivityOptions create() {
        RetryOptions retryOptions = RetryOptions.newBuilder()
            .setInitialInterval(Duration.ofSeconds(1))
            .setBackoffCoefficient(1.0)
            .setMaximumAttempts(3)
            .setDoNotRetry(PermanentPaymentException.class.getName())
            .build();
        return ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofSeconds(10))
            .setRetryOptions(retryOptions)
            .build();
    }
}
