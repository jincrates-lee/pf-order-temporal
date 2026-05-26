package com.jincrates.pforder.temporal.order;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "app.temporal.worker.enabled=false"
)
class OrderControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createsAndReadsOrderStatus() {
        CreateOrderRequest request = new CreateOrderRequest(
            "customer-api",
            List.of(new CreateOrderItemRequest("sku-api", 1, 19000)),
            PaymentScenario.SUCCESS
        );

        ResponseEntity<OrderResponse> createResponse = restTemplate.postForEntity(
            "/api/orders",
            request,
            OrderResponse.class
        );

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        OrderResponse created = createResponse.getBody();
        assertThat(created).isNotNull();
        assertThat(created.workflowId()).isEqualTo("order-" + created.orderId());
        assertThat(created.status()).isEqualTo(OrderStatus.PROCESSING);
        assertThat(created.paymentStatus()).isEqualTo(PaymentStatus.PENDING);

        ResponseEntity<OrderResponse> getResponse = restTemplate.getForEntity(
            "/api/orders/{orderId}",
            OrderResponse.class,
            created.orderId()
        );

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isEqualTo(created);
    }

    @Test
    void rejectsOrderWithoutItems() {
        CreateOrderRequest request = new CreateOrderRequest("customer-api", List.of(), PaymentScenario.SUCCESS);

        ResponseEntity<ErrorResponse> response = restTemplate.postForEntity(
            "/api/orders",
            request,
            ErrorResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).contains("items");
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        OrderWorkflowStarter orderWorkflowStarter() {
            return request -> {
            };
        }
    }
}
