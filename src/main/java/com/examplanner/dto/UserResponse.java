package com.examplanner.dto;

import com.examplanner.entity.Role;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        String email,
        Role role,
        boolean enabled,
        Long profileId,
        String referenceCode,
        String department
) {
}
