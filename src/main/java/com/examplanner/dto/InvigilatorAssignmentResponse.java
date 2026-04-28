package com.examplanner.dto;

import java.time.LocalDateTime;

public record InvigilatorAssignmentResponse(
        Long assignmentId,
        Long scheduleId,
        String courseCode,
        String courseTitle,
        String hallCode,
        String hallName,
        String examDate,
        String session,
        String instructions,
        String incidentReport,
        LocalDateTime assignedAt
) {
}
