package com.examplanner.controller;

import com.examplanner.dto.ApiResponse;
import com.examplanner.dto.AssignInvigilatorRequest;
import com.examplanner.dto.CourseResponse;
import com.examplanner.dto.CreateCourseRequest;
import com.examplanner.dto.CreateExamScheduleRequest;
import com.examplanner.dto.CreateHallRequest;
import com.examplanner.dto.CreateUserRequest;
import com.examplanner.dto.EnrollmentRequest;
import com.examplanner.dto.EnrollmentResponse;
import com.examplanner.dto.ExamReportResponse;
import com.examplanner.dto.ExamScheduleResponse;
import com.examplanner.dto.GenerateReportRequest;
import com.examplanner.dto.HallResponse;
import com.examplanner.dto.InvigilatorAssignmentResponse;
import com.examplanner.dto.RoleUpdateRequest;
import com.examplanner.dto.SeatingPlanResponse;
import com.examplanner.dto.UserResponse;
import com.examplanner.entity.ReportType;
import com.examplanner.service.CourseService;
import com.examplanner.service.HallService;
import com.examplanner.service.ReportService;
import com.examplanner.service.ScheduleService;
import com.examplanner.service.SeatingService;
import com.examplanner.service.UserService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final CourseService courseService;
    private final HallService hallService;
    private final ScheduleService scheduleService;
    private final SeatingService seatingService;
    private final ReportService reportService;

    @PostMapping("/users")
    public ApiResponse<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ApiResponse.<UserResponse>builder().success(true).message("User created").data(userService.createUser(request)).build();
    }

    @GetMapping("/users")
    public ApiResponse<List<UserResponse>> getUsers() {
        return ApiResponse.<List<UserResponse>>builder().success(true).message("Users fetched").data(userService.getAllUsers()).build();
    }

    @PutMapping("/users/{userId}/role")
    public ApiResponse<UserResponse> updateRole(@PathVariable Long userId, @Valid @RequestBody RoleUpdateRequest request) {
        return ApiResponse.<UserResponse>builder().success(true).message("Role updated").data(userService.updateRole(userId, request)).build();
    }

    @DeleteMapping("/users/{userId}")
    public ApiResponse<Void> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ApiResponse.<Void>builder().success(true).message("User deleted").build();
    }

    @PostMapping("/courses")
    public ApiResponse<CourseResponse> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        return ApiResponse.<CourseResponse>builder().success(true).message("Course created").data(courseService.createCourse(request)).build();
    }

    @GetMapping("/courses")
    public ApiResponse<List<CourseResponse>> getCourses() {
        return ApiResponse.<List<CourseResponse>>builder().success(true).message("Courses fetched").data(courseService.getCourses()).build();
    }

    @DeleteMapping("/courses/{courseId}")
    public ApiResponse<Void> deleteCourse(@PathVariable Long courseId) {
        courseService.deleteCourse(courseId);
        return ApiResponse.<Void>builder().success(true).message("Course deleted").build();
    }

    @PostMapping("/enrollments")
    public ApiResponse<Void> enrollStudent(@Valid @RequestBody EnrollmentRequest request) {
        courseService.enrollStudent(request);
        return ApiResponse.<Void>builder().success(true).message("Student enrolled").build();
    }

    @GetMapping("/enrollments")
    public ApiResponse<List<EnrollmentResponse>> getEnrollments() {
        return ApiResponse.<List<EnrollmentResponse>>builder()
                .success(true)
                .message("Enrollments fetched")
                .data(courseService.getEnrollments())
                .build();
    }

    @DeleteMapping("/enrollments")
    public ApiResponse<Void> removeEnrollment(@RequestParam Long studentId, @RequestParam Long courseId) {
        courseService.removeEnrollment(studentId, courseId);
        return ApiResponse.<Void>builder().success(true).message("Enrollment removed").build();
    }

    @PostMapping("/halls")
    public ApiResponse<HallResponse> createHall(@Valid @RequestBody CreateHallRequest request) {
        return ApiResponse.<HallResponse>builder().success(true).message("Hall created").data(hallService.createHall(request)).build();
    }

    @GetMapping("/halls")
    public ApiResponse<List<HallResponse>> getHalls() {
        return ApiResponse.<List<HallResponse>>builder().success(true).message("Halls fetched").data(hallService.getHalls()).build();
    }

    @DeleteMapping("/halls/{hallId}")
    public ApiResponse<Void> deleteHall(@PathVariable Long hallId) {
        hallService.deleteHall(hallId);
        return ApiResponse.<Void>builder().success(true).message("Hall deleted").build();
    }

    @PostMapping("/schedules")
    public ApiResponse<ExamScheduleResponse> createSchedule(@Valid @RequestBody CreateExamScheduleRequest request) {
        return ApiResponse.<ExamScheduleResponse>builder().success(true).message("Exam schedule created").data(scheduleService.createSchedule(request)).build();
    }

    @GetMapping("/schedules")
    public ApiResponse<List<ExamScheduleResponse>> getSchedules() {
        return ApiResponse.<List<ExamScheduleResponse>>builder().success(true).message("Schedules fetched").data(scheduleService.getSchedules()).build();
    }

    @PostMapping("/schedules/{scheduleId}/seating")
    public ApiResponse<List<SeatingPlanResponse>> generateSeating(@PathVariable Long scheduleId) {
        return ApiResponse.<List<SeatingPlanResponse>>builder().success(true).message("Seating generated").data(seatingService.generateSeating(scheduleId)).build();
    }

    @GetMapping("/schedules/{scheduleId}/seating")
    public ApiResponse<List<SeatingPlanResponse>> getSeating(@PathVariable Long scheduleId) {
        return ApiResponse.<List<SeatingPlanResponse>>builder().success(true).message("Seating fetched").data(seatingService.getSeating(scheduleId)).build();
    }

    @PostMapping("/schedules/{scheduleId}/invigilators")
    public ApiResponse<InvigilatorAssignmentResponse> assignInvigilator(
            @PathVariable Long scheduleId,
            @Valid @RequestBody AssignInvigilatorRequest request
    ) {
        return ApiResponse.<InvigilatorAssignmentResponse>builder().success(true).message("Invigilator assigned").data(scheduleService.assignInvigilator(scheduleId, request)).build();
    }

    @PostMapping("/reports")
    public ApiResponse<ExamReportResponse> generateReport(Authentication authentication, @Valid @RequestBody GenerateReportRequest request) {
        return ApiResponse.<ExamReportResponse>builder()
                .success(true)
                .message("Report generated")
                .data(reportService.generateReport(authentication.getName(), request))
                .build();
    }

    @GetMapping("/reports")
    public ApiResponse<List<ExamReportResponse>> getReports(
            @RequestParam ReportType type,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate
    ) {
        return ApiResponse.<List<ExamReportResponse>>builder()
                .success(true)
                .message("Reports fetched")
                .data(reportService.fetchReports(type, startDate, endDate))
                .build();
    }
}
