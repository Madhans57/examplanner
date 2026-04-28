package com.examplanner.dto;

import com.examplanner.entity.ReportType;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExamReportResponse(
        Long id,
        ReportType reportType,
        LocalDate reportDate,
        LocalDateTime generatedAt,
        String generatedBy,
        String payload
) {
}
