package com.shopsphere.order.event;

import java.util.List;

public record OrderCancelledEvent(
        Long orderId,
        List<OrderCreatedEvent.Item> items) {
}
