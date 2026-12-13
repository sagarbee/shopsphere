package com.shopsphere.order.auth.dto;

public record RegisterResponse(
        Long userId,
        String email,
        String message
) {
}
