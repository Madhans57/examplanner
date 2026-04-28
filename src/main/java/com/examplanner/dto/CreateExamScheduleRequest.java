package com.examplanner.dto;

import com.examplanner.entity.ExamSession;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateExamScheduleRequest(
        @NotNull Long courseId,
        @NotNull @FutureOrPresent LocalDate examDate,
        @NotNull ExamSession session,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime
) {
}
