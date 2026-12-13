package com.shopsphere.order.dto;

import com.shopsphere.order.entity.Order;
import com.shopsphere.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummary(
        Long id,
        OrderStatus status,
        BigDecimal totalAmount,
        LocalDateTime createdAt
) {
    public static OrderSummary from(Order order){
        return new OrderSummary(order.getId(),order.getStatus(),order.getTotalAmount(),order.getCreatedAt());
    }
}
