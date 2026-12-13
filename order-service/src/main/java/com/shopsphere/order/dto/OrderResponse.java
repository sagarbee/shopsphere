package com.shopsphere.order.dto;

import com.shopsphere.order.entity.Order;
import com.shopsphere.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse (
        Long id,
        OrderStatus status,
        BigDecimal totalAmount,
        String failureReason,
        LocalDateTime createdAt,
        List<OrderItemResponse> items
){
    public static OrderResponse from(Order order){
        List<OrderItemResponse> items = order.getItems().stream().map(i -> new OrderItemResponse(i.getProductId(),i.getProductName(),i.getUnitPrice(),i.getQuantity(),i.getLineTotal())).toList();
        return new OrderResponse(order.getId(), order.getStatus(),order.getTotalAmount(),order.getFailureReason(),order.getCreatedAt(),items);
    }
}
