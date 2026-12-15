package com.shopsphere.product.event;

import java.util.List;

public record OrderCreatedEvent(
        Long orderId,
        String userEmail,
        List<Item> items
) {
    public record Item(Long productId, int quantity){

    }
}
