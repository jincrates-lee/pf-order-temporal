package com.example.order.interfaces;

import java.math.BigDecimal;

public record CreateOrderRequest(BigDecimal amount, String currency) {
}
