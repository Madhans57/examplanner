package com.examplanner.dto;

public record SeatingPlanResponse(
        Long studentId,
        String studentName,
        String studentCode,
        Integer seatRow,
        Integer seatColumn,
        String seatNumber
) {
}
