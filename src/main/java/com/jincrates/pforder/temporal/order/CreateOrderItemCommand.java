package com.jincrates.pforder.temporal.order;

public record CreateOrderItemCommand(String sku, int quantity, long unitPrice) {
    OrderItem toOrderItem() {
        return new OrderItem(sku, quantity, unitPrice);
    }
}
