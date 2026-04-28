package com.examplanner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IncidentReportRequest(
        @NotBlank @Size(max = 2000) String incidentReport
) {
}
