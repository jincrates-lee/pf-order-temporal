package com.jincrates.pforder.temporal.order;

public record OrderItem(String sku, int quantity, long unitPrice) {
    public OrderItem {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("item sku must not be blank");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("item quantity must be greater than zero");
        }
        if (unitPrice < 1) {
            throw new IllegalArgumentException("item unitPrice must be greater than zero");
        }
    }

    public long subtotal() {
        return unitPrice * quantity;
    }
}
