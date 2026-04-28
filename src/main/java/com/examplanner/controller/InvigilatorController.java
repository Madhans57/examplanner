package com.examplanner.controller;

import com.examplanner.dto.ApiResponse;
import com.examplanner.dto.AttendanceMarkRequest;
import com.examplanner.dto.AttendanceRecordResponse;
import com.examplanner.dto.IncidentReportRequest;
import com.examplanner.dto.InvigilatorAssignmentResponse;
import com.examplanner.service.InvigilatorService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/invigilator")
@RequiredArgsConstructor
@PreAuthorize("hasRole('INVIGILATOR')")
public class InvigilatorController {

    private final InvigilatorService invigilatorService;

    @GetMapping("/assignments")
    public ApiResponse<List<InvigilatorAssignmentResponse>> getAssignments(Authentication authentication) {
        return ApiResponse.<List<InvigilatorAssignmentResponse>>builder()
                .success(true)
                .message("Assignments fetched")
                .data(invigilatorService.getAssignments(authentication.getName()))
                .build();
    }

    @PostMapping("/assignments/{assignmentId}/attendance")
    public ApiResponse<List<AttendanceRecordResponse>> markAttendance(
            Authentication authentication,
            @PathVariable Long assignmentId,
            @Valid @RequestBody AttendanceMarkRequest request
    ) {
        return ApiResponse.<List<AttendanceRecordResponse>>builder()
                .success(true)
                .message("Attendance marked")
                .data(invigilatorService.markAttendance(authentication.getName(), assignmentId, request))
                .build();
    }

    @PostMapping("/assignments/{assignmentId}/incident")
    public ApiResponse<InvigilatorAssignmentResponse> reportIncident(
            Authentication authentication,
            @PathVariable Long assignmentId,
            @Valid @RequestBody IncidentReportRequest request
    ) {
        return ApiResponse.<InvigilatorAssignmentResponse>builder()
                .success(true)
                .message("Incident report updated")
                .data(invigilatorService.reportIncident(authentication.getName(), assignmentId, request))
                .build();
    }
}
