package com.examplanner.dto;

import com.examplanner.entity.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AttendanceEntryRequest(
        @NotNull Long studentId,
        @NotNull AttendanceStatus status,
        @Size(max = 500) String remarks
) {
}
