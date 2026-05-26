package com.jincrates.pforder.temporal.order;

public record CreateOrderItemRequest(String sku, int quantity, long unitPrice) {
    CreateOrderItemCommand toCommand() {
        return new CreateOrderItemCommand(sku, quantity, unitPrice);
    }
}
