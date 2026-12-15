package com.shopsphere.product.event;

public record StockResultEvent (
        Long orderId,
        boolean reserved,
        String reason
){
}
