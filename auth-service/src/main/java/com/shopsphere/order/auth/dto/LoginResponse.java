package com.shopsphere.order.auth.dto;

public record LoginResponse (
        String accessToken,
        String tokenType
){
}
