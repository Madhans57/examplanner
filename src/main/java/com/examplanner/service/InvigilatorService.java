package com.examplanner.service;

import com.examplanner.dto.AttendanceMarkRequest;
import com.examplanner.dto.AttendanceRecordResponse;
import com.examplanner.dto.IncidentReportRequest;
import com.examplanner.dto.InvigilatorAssignmentResponse;
import com.examplanner.entity.AttendanceRecord;
import com.examplanner.entity.Invigilator;
import com.examplanner.entity.InvigilatorAssignment;
import com.examplanner.entity.Student;
import com.examplanner.exception.BadRequestException;
import com.examplanner.exception.NotFoundException;
import com.examplanner.repository.EnrollmentRepository;
import com.examplanner.repository.AttendanceRecordRepository;
import com.examplanner.repository.InvigilatorAssignmentRepository;
import com.examplanner.repository.InvigilatorRepository;
import com.examplanner.repository.StudentRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class InvigilatorService {

    private final InvigilatorRepository invigilatorRepository;
    private final InvigilatorAssignmentRepository assignmentRepository;
    private final StudentRepository studentRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<InvigilatorAssignmentResponse> getAssignments(String username) {
        Invigilator invigilator = invigilatorRepository.findByUserUsername(username)
                .orElseThrow(() -> new NotFoundException("Invigilator profile not found"));
        return assignmentRepository.findDetailedByInvigilatorId(invigilator.getId())
                .stream()
                .map(DtoMapper::toAssignmentResponse)
                .toList();
    }

    @Transactional
    public List<AttendanceRecordResponse> markAttendance(String username, Long assignmentId, AttendanceMarkRequest request) {
        Invigilator invigilator = invigilatorRepository.findByUserUsername(username)
                .orElseThrow(() -> new NotFoundException("Invigilator profile not found"));
        InvigilatorAssignment assignment = assignmentRepository.findByIdAndInvigilatorId(assignmentId, invigilator.getId())
                .orElseThrow(() -> new NotFoundException("Assignment not found"));

        List<AttendanceRecord> records = new ArrayList<>();
        for (var entry : request.entries()) {
            Student student = studentRepository.findById(entry.studentId())
                    .orElseThrow(() -> new NotFoundException("Student not found"));
            if (!enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), assignment.getSchedule().getCourse().getId())) {
                throw new BadRequestException("Student " + student.getStudentCode() + " is not enrolled for this exam");
            }
            AttendanceRecord record = attendanceRecordRepository.findByScheduleId(assignment.getSchedule().getId()).stream()
                    .filter(existing -> existing.getStudent().getId().equals(student.getId()))
                    .findFirst()
                    .orElseGet(() -> AttendanceRecord.builder()
                            .schedule(assignment.getSchedule())
                            .student(student)
                            .build());
            record.setMarkedBy(invigilator);
            record.setStatus(entry.status());
            record.setRemarks(entry.remarks());
            record.setMarkedAt(LocalDateTime.now());
            records.add(record);
        }
        List<AttendanceRecord> saved = attendanceRecordRepository.saveAll(records);
        log.info("Invigilator {} marked {} attendance records for assignment {}", username, saved.size(), assignmentId);
        return saved.stream().map(DtoMapper::toAttendanceResponse).toList();
    }

    @Transactional
    public InvigilatorAssignmentResponse reportIncident(String username, Long assignmentId, IncidentReportRequest request) {
        Invigilator invigilator = invigilatorRepository.findByUserUsername(username)
                .orElseThrow(() -> new NotFoundException("Invigilator profile not found"));
        InvigilatorAssignment assignment = assignmentRepository.findByIdAndInvigilatorId(assignmentId, invigilator.getId())
                .orElseThrow(() -> new NotFoundException("Assignment not found"));
        assignment.setIncidentReport(request.incidentReport());
        assignmentRepository.save(assignment);
        log.info("Invigilator {} updated incident report for assignment {}", username, assignmentId);
        return DtoMapper.toAssignmentResponse(assignment);
    }
}
