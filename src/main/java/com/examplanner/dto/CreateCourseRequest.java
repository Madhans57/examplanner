package com.examplanner.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCourseRequest(
        @NotBlank @Size(max = 30) String code,
        @NotBlank @Size(max = 120) String title,
        @NotNull @Min(1) @Max(10) Integer credits
) {
}
