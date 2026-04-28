package com.examplanner.dto;

import com.examplanner.entity.AttendanceStatus;
import java.time.LocalDateTime;

public record AttendanceRecordResponse(
        Long studentId,
        String studentName,
        String studentCode,
        AttendanceStatus status,
        String remarks,
        LocalDateTime markedAt
) {
}
