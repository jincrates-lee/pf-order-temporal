package com.example.order.workflow;

import java.time.Duration;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderWorkflowActivityOptionsTest {

    @Test
    void defaultActivityOptionsSetTimeoutAndRetryPolicy() {
        var options = OrderWorkflowActivityOptions.defaults();

        assertThat(options.getStartToCloseTimeout()).isEqualTo(Duration.ofSeconds(10));
        assertThat(options.getScheduleToCloseTimeout()).isEqualTo(Duration.ofSeconds(30));
        assertThat(options.getRetryOptions().getInitialInterval()).isEqualTo(Duration.ofSeconds(1));
        assertThat(options.getRetryOptions().getMaximumInterval()).isEqualTo(Duration.ofSeconds(10));
        assertThat(options.getRetryOptions().getMaximumAttempts()).isEqualTo(3);
    }
}
