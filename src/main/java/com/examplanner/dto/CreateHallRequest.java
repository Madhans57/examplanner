package com.examplanner.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateHallRequest(
        @NotBlank @Size(max = 40) String code,
        @NotBlank @Size(max = 120) String name,
        @NotNull @Min(1) Integer capacity,
        @NotNull @Min(1) Integer rowsCount,
        @NotNull @Min(1) Integer columnsCount
) {
}
