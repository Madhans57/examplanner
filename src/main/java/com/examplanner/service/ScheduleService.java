package com.examplanner.service;

import com.examplanner.dto.AssignInvigilatorRequest;
import com.examplanner.dto.CreateExamScheduleRequest;
import com.examplanner.dto.ExamScheduleResponse;
import com.examplanner.dto.InvigilatorAssignmentResponse;
import com.examplanner.entity.Course;
import com.examplanner.entity.Enrollment;
import com.examplanner.entity.ExamHall;
import com.examplanner.entity.ExamSchedule;
import com.examplanner.entity.ExamSession;
import com.examplanner.entity.ExamStatus;
import com.examplanner.entity.Invigilator;
import com.examplanner.entity.InvigilatorAssignment;
import com.examplanner.exception.BadRequestException;
import com.examplanner.exception.ConflictException;
import com.examplanner.exception.NotFoundException;
import com.examplanner.repository.CourseRepository;
import com.examplanner.repository.EnrollmentRepository;
import com.examplanner.repository.ExamHallRepository;
import com.examplanner.repository.ExamScheduleRepository;
import com.examplanner.repository.InvigilatorAssignmentRepository;
import com.examplanner.repository.InvigilatorRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ScheduleService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ExamHallRepository examHallRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final InvigilatorRepository invigilatorRepository;
    private final InvigilatorAssignmentRepository invigilatorAssignmentRepository;

    @Transactional
    public ExamScheduleResponse createSchedule(CreateExamScheduleRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BadRequestException("End time must be after start time");
        }

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Course not found"));

        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(course.getId());
        if (enrollments.isEmpty()) {
            throw new BadRequestException("Cannot schedule exam for a course with no enrolled students");
        }

        validateStudentConflicts(enrollments, request.examDate(), request.session());

        long expectedStudents = enrollments.size();
        ExamHall hall = examHallRepository.findByActiveTrueAndCapacityGreaterThanEqualOrderByCapacityAsc(expectedStudents)
                .stream()
                .filter(candidate -> {
                    long currentExpected = examScheduleRepository.sumExpectedStudentsByHallAndDateAndSession(
                            candidate.getId(), request.examDate(), request.session());
                    return candidate.getCapacity() >= (currentExpected + expectedStudents);
                })
                .findFirst()
                .orElseThrow(() -> new ConflictException("No available hall can accommodate this exam"));

        ExamSchedule schedule = examScheduleRepository.save(ExamSchedule.builder()
                .course(course)
                .examDate(request.examDate())
                .session(request.session())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .expectedStudents((int) expectedStudents)
                .hall(hall)
                .status(ExamStatus.SCHEDULED)
                .build());

        log.info("Created exam schedule {} for course {} in hall {}", schedule.getId(), course.getCode(), hall.getCode());
        return DtoMapper.toScheduleResponse(schedule);
    }

    @Transactional
    public List<ExamScheduleResponse> getSchedules() {
        return examScheduleRepository.findAllWithDetails().stream().map(DtoMapper::toScheduleResponse).toList();
    }

    @Transactional
    public InvigilatorAssignmentResponse assignInvigilator(Long scheduleId, AssignInvigilatorRequest request) {
        ExamSchedule schedule = examScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NotFoundException("Exam schedule not found"));
        Invigilator invigilator = invigilatorRepository.findById(request.invigilatorId())
                .orElseThrow(() -> new NotFoundException("Invigilator not found"));

        if (invigilatorAssignmentRepository.existsByScheduleIdAndInvigilatorId(scheduleId, invigilator.getId())) {
            throw new ConflictException("Invigilator is already assigned to this schedule");
        }
        if (invigilatorAssignmentRepository.existsDutyConflictOutsideHall(
                invigilator.getId(), schedule.getExamDate(), schedule.getSession(), schedule.getHall().getId())) {
            throw new ConflictException("Invigilator already has a duty in another hall for the same date and session");
        }

        InvigilatorAssignment assignment = invigilatorAssignmentRepository.save(InvigilatorAssignment.builder()
                .schedule(schedule)
                .invigilator(invigilator)
                .assignedAt(LocalDateTime.now())
                .instructions(request.instructions())
                .build());
        log.info("Assigned invigilator {} to schedule {}", invigilator.getEmployeeCode(), scheduleId);
        return DtoMapper.toAssignmentResponse(assignment);
    }

    private void validateStudentConflicts(List<Enrollment> enrollments, LocalDate examDate, ExamSession session) {
        for (Enrollment enrollment : enrollments) {
            if (examScheduleRepository.existsStudentConflict(enrollment.getStudent().getId(), examDate, session)) {
                throw new ConflictException("Student conflict detected for student " + enrollment.getStudent().getStudentCode());
            }
        }
    }
}
