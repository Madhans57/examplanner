package com.examplanner.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.examplanner.dto.ExamReportResponse;
import com.examplanner.dto.GenerateReportRequest;
import com.examplanner.entity.ExamReport;
import com.examplanner.entity.ExamSchedule;
import com.examplanner.entity.ReportType;
import com.examplanner.entity.User;
import com.examplanner.exception.BadRequestException;
import com.examplanner.repository.AttendanceRecordRepository;
import com.examplanner.repository.ExamReportRepository;
import com.examplanner.repository.ExamScheduleRepository;
import com.examplanner.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReportService {

    private final ExamScheduleRepository examScheduleRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final ExamReportRepository examReportRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public ExamReportResponse generateReport(String username, GenerateReportRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("End date must be on or after start date");
        }
        User user = userRepository.findByUsername(username).orElseThrow();
        Map<String, Object> payload = switch (request.reportType()) {
            case ATTENDANCE_PERCENTAGE -> attendanceReport(request.startDate(), request.endDate());
            case HALL_UTILIZATION -> hallUtilizationReport(request.startDate(), request.endDate());
        };
        String json = toJson(payload);
        ExamReport report = examReportRepository.save(ExamReport.builder()
                .reportType(request.reportType())
                .reportDate(request.endDate())
                .generatedAt(LocalDateTime.now())
                .generatedBy(user)
                .payload(json)
                .build());
        log.info("Generated {} report by {}", request.reportType(), username);
        return DtoMapper.toReportResponse(report);
    }

    @Transactional(readOnly = true)
    public List<ExamReportResponse> fetchReports(ReportType reportType, LocalDate startDate, LocalDate endDate) {
        return examReportRepository.findDetailedByReportTypeAndReportDateBetween(reportType, startDate, endDate)
                .stream()
                .map(DtoMapper::toReportResponse)
                .toList();
    }

    private Map<String, Object> attendanceReport(LocalDate startDate, LocalDate endDate) {
        List<ExamSchedule> schedules = examScheduleRepository.findDetailedByExamDateBetween(startDate, endDate);
        List<Map<String, Object>> items = schedules.stream().map(schedule -> {
            long presentCount = attendanceRecordRepository.countPresentByScheduleId(schedule.getId());
            double attendancePercentage = schedule.getExpectedStudents() == 0
                    ? 0.0
                    : (presentCount * 100.0) / schedule.getExpectedStudents();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("scheduleId", schedule.getId());
            item.put("courseCode", schedule.getCourse().getCode());
            item.put("examDate", schedule.getExamDate());
            item.put("session", schedule.getSession());
            item.put("presentCount", presentCount);
            item.put("expectedStudents", schedule.getExpectedStudents());
            item.put("attendancePercentage", attendancePercentage);
            return item;
        }).toList();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", ReportType.ATTENDANCE_PERCENTAGE);
        payload.put("from", startDate);
        payload.put("to", endDate);
        payload.put("items", items);
        return payload;
    }

    private Map<String, Object> hallUtilizationReport(LocalDate startDate, LocalDate endDate) {
        List<ExamSchedule> schedules = examScheduleRepository.findDetailedByExamDateBetween(startDate, endDate);
        List<Map<String, Object>> items = schedules.stream().map(schedule -> {
            double utilization = schedule.getHall().getCapacity() == 0
                    ? 0.0
                    : (schedule.getExpectedStudents() * 100.0) / schedule.getHall().getCapacity();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("scheduleId", schedule.getId());
            item.put("hallCode", schedule.getHall().getCode());
            item.put("hallCapacity", schedule.getHall().getCapacity());
            item.put("occupiedSeats", schedule.getExpectedStudents());
            item.put("utilizationPercentage", utilization);
            item.put("examDate", schedule.getExamDate());
            item.put("session", schedule.getSession());
            return item;
        }).toList();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", ReportType.HALL_UTILIZATION);
        payload.put("from", startDate);
        payload.put("to", endDate);
        payload.put("items", items);
        return payload;
    }

    private String toJson(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize report payload");
        }
    }
}
