package com.examplanner.dto;

public record StudentScheduleResponse(
        ExamScheduleResponse schedule,
        SeatingPlanResponse seating
) {
}
