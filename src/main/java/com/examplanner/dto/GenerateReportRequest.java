package com.examplanner.dto;

import com.examplanner.entity.ReportType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record GenerateReportRequest(
        @NotNull ReportType reportType,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {
}
