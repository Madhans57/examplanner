package com.examplanner.service;

import com.examplanner.dto.AttendanceRecordResponse;
import com.examplanner.dto.CourseResponse;
import com.examplanner.dto.EnrollmentResponse;
import com.examplanner.dto.ExamReportResponse;
import com.examplanner.dto.ExamScheduleResponse;
import com.examplanner.dto.HallResponse;
import com.examplanner.dto.InvigilatorAssignmentResponse;
import com.examplanner.dto.SeatingPlanResponse;
import com.examplanner.dto.UserResponse;
import com.examplanner.entity.AttendanceRecord;
import com.examplanner.entity.Course;
import com.examplanner.entity.Enrollment;
import com.examplanner.entity.ExamHall;
import com.examplanner.entity.ExamReport;
import com.examplanner.entity.ExamSchedule;
import com.examplanner.entity.Invigilator;
import com.examplanner.entity.InvigilatorAssignment;
import com.examplanner.entity.SeatingPlan;
import com.examplanner.entity.Student;
import com.examplanner.entity.User;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponse toUserResponse(User user) {
        String referenceCode = null;
        String department = null;
        Long profileId = null;
        if (user.getStudentProfile() != null) {
            profileId = user.getStudentProfile().getId();
            referenceCode = user.getStudentProfile().getStudentCode();
            department = user.getStudentProfile().getDepartment();
        } else if (user.getInvigilatorProfile() != null) {
            profileId = user.getInvigilatorProfile().getId();
            referenceCode = user.getInvigilatorProfile().getEmployeeCode();
            department = user.getInvigilatorProfile().getDepartment();
        }
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                profileId,
                referenceCode,
                department
        );
    }

    public static CourseResponse toCourseResponse(Course course) {
        return new CourseResponse(course.getId(), course.getCode(), course.getTitle(), course.getCredits(), course.isActive());
    }

    public static EnrollmentResponse toEnrollmentResponse(Enrollment enrollment) {
        Student student = enrollment.getStudent();
        Course course = enrollment.getCourse();
        return new EnrollmentResponse(
                enrollment.getId(),
                student.getId(),
                student.getStudentCode(),
                student.getUser().getFullName(),
                course.getId(),
                course.getCode(),
                course.getTitle(),
                enrollment.getEnrolledAt()
        );
    }

    public static HallResponse toHallResponse(ExamHall hall) {
        return new HallResponse(hall.getId(), hall.getCode(), hall.getName(), hall.getCapacity(), hall.getRowsCount(), hall.getColumnsCount(), hall.isActive());
    }

    public static ExamScheduleResponse toScheduleResponse(ExamSchedule schedule) {
        return new ExamScheduleResponse(
                schedule.getId(),
                schedule.getCourse().getId(),
                schedule.getCourse().getCode(),
                schedule.getCourse().getTitle(),
                schedule.getExamDate(),
                schedule.getSession(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getExpectedStudents(),
                toHallResponse(schedule.getHall()),
                schedule.getStatus()
        );
    }

    public static SeatingPlanResponse toSeatingResponse(SeatingPlan seatingPlan) {
        Student student = seatingPlan.getStudent();
        return new SeatingPlanResponse(
                student.getId(),
                student.getUser().getFullName(),
                student.getStudentCode(),
                seatingPlan.getSeatRow(),
                seatingPlan.getSeatColumn(),
                seatingPlan.getSeatNumber()
        );
    }

    public static InvigilatorAssignmentResponse toAssignmentResponse(InvigilatorAssignment assignment) {
        return new InvigilatorAssignmentResponse(
                assignment.getId(),
                assignment.getSchedule().getId(),
                assignment.getSchedule().getCourse().getCode(),
                assignment.getSchedule().getCourse().getTitle(),
                assignment.getSchedule().getHall().getCode(),
                assignment.getSchedule().getHall().getName(),
                assignment.getSchedule().getExamDate().toString(),
                assignment.getSchedule().getSession().name(),
                assignment.getInstructions(),
                assignment.getIncidentReport(),
                assignment.getAssignedAt()
        );
    }

    public static AttendanceRecordResponse toAttendanceResponse(AttendanceRecord record) {
        return new AttendanceRecordResponse(
                record.getStudent().getId(),
                record.getStudent().getUser().getFullName(),
                record.getStudent().getStudentCode(),
                record.getStatus(),
                record.getRemarks(),
                record.getMarkedAt()
        );
    }

    public static ExamReportResponse toReportResponse(ExamReport report) {
        return new ExamReportResponse(
                report.getId(),
                report.getReportType(),
                report.getReportDate(),
                report.getGeneratedAt(),
                report.getGeneratedBy().getUsername(),
                report.getPayload()
        );
    }
}
