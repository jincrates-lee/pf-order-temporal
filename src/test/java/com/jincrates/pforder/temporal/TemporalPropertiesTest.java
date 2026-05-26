package com.jincrates.pforder.temporal;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "app.temporal.target=temporal.example:7233",
    "app.temporal.namespace=orders",
    "app.temporal.task-queue=orders-task-queue"
})
class TemporalPropertiesTest {

    @Autowired
    private TemporalProperties temporalProperties;

    @Test
    void bindsTemporalRuntimeSettings() {
        assertThat(temporalProperties.target()).isEqualTo("temporal.example:7233");
        assertThat(temporalProperties.namespace()).isEqualTo("orders");
        assertThat(temporalProperties.taskQueue()).isEqualTo("orders-task-queue");
    }
}
