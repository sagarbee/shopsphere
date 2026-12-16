package com.shopsphere.product.event;

import java.util.List;

public record OrderCancelledEvent(
        Long orderId,
        List<OrderCreatedEvent.Item> items) {
}
