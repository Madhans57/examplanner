package com.examplanner.dto;

public record LoginResponse(
        String token,
        UserResponse user
) {
}
