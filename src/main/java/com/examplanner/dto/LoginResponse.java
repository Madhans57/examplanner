package com.examplanner.dto;

public record LoginResponse(
        String token,
        long expiresInMs,
        UserResponse user
) {
}
