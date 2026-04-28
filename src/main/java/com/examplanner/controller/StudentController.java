package com.examplanner.controller;

import com.examplanner.dto.ApiResponse;
import com.examplanner.dto.StudentScheduleResponse;
import com.examplanner.service.StudentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/schedules")
    public ApiResponse<List<StudentScheduleResponse>> getSchedules(Authentication authentication) {
        return ApiResponse.<List<StudentScheduleResponse>>builder()
                .success(true)
                .message("Student schedules fetched")
                .data(studentService.getMySchedules(authentication.getName()))
                .build();
    }

    @GetMapping("/admit-cards/{scheduleId}")
    public ResponseEntity<byte[]> downloadAdmitCard(Authentication authentication, @PathVariable Long scheduleId) {
        byte[] pdf = studentService.generateAdmitCard(authentication.getName(), scheduleId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("admit-card-" + scheduleId + ".pdf").build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
