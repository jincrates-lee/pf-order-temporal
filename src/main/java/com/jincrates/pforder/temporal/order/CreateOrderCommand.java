package com.jincrates.pforder.temporal.order;

import java.util.List;

public record CreateOrderCommand(
    String customerId,
    List<CreateOrderItemCommand> items,
    PaymentScenario paymentScenario
) {
}
