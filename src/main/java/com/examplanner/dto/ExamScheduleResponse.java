package com.examplanner.dto;

import com.examplanner.entity.ExamSession;
import com.examplanner.entity.ExamStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public record ExamScheduleResponse(
        Long id,
        Long courseId,
        String courseCode,
        String courseTitle,
        LocalDate examDate,
        ExamSession session,
        LocalTime startTime,
        LocalTime endTime,
        Integer expectedStudents,
        HallResponse hall,
        ExamStatus status
) {
}
