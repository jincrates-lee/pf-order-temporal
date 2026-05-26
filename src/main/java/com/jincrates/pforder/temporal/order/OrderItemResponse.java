package com.jincrates.pforder.temporal.order;

public record OrderItemResponse(String sku, int quantity, long unitPrice, long subtotal) {
    static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(item.sku(), item.quantity(), item.unitPrice(), item.subtotal());
    }
}
