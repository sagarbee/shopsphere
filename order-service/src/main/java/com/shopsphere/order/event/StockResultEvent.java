package com.shopsphere.order.event;

public record StockResultEvent(
        Long orderId,
        boolean reserved,
        String reason) {
}
