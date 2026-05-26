package com.jincrates.pforder.temporal.order;

import java.util.List;

public record CreateOrderRequest(
    String customerId,
    List<CreateOrderItemRequest> items,
    PaymentScenario paymentScenario
) {
    CreateOrderCommand toCommand() {
        List<CreateOrderItemCommand> itemCommands = items == null
            ? List.of()
            : items.stream().map(CreateOrderItemRequest::toCommand).toList();
        return new CreateOrderCommand(customerId, itemCommands, paymentScenario);
    }
}
