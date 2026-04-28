package com.examplanner.dto;

public record CourseResponse(
        Long id,
        String code,
        String title,
        Integer credits,
        boolean active
) {
}
