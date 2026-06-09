package com.examplanner.dto;

import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        String studentCode,
        String studentName,
        Long courseId,
        String courseCode,
        String courseTitle,
        LocalDateTime enrolledAt
) {
}
