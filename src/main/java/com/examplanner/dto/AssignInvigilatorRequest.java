package com.examplanner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AssignInvigilatorRequest(
        @NotNull Long invigilatorId,
        @Size(max = 500) String instructions
) {
}
