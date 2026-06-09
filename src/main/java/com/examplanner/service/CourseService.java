package com.examplanner.service;

import com.examplanner.dto.CourseResponse;
import com.examplanner.dto.CreateCourseRequest;
import com.examplanner.dto.EnrollmentRequest;
import com.examplanner.dto.EnrollmentResponse;
import com.examplanner.exception.ConflictException;
import com.examplanner.exception.NotFoundException;
import com.examplanner.entity.Course;
import com.examplanner.entity.Enrollment;
import com.examplanner.entity.Student;
import com.examplanner.repository.CourseRepository;
import com.examplanner.repository.EnrollmentRepository;
import com.examplanner.repository.StudentRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;

    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {
        if (courseRepository.existsByCode(request.code())) {
            throw new ConflictException("Course code already exists");
        }
        Course course = courseRepository.save(Course.builder()
                .code(request.code())
                .title(request.title())
                .credits(request.credits())
                .active(true)
                .build());
        log.info("Created course {}", course.getCode());
        return DtoMapper.toCourseResponse(course);
    }

    public List<CourseResponse> getCourses() {
        return courseRepository.findAll().stream().map(DtoMapper::toCourseResponse).toList();
    }

    public List<EnrollmentResponse> getEnrollments() {
        return enrollmentRepository.findAllByOrderByEnrolledAtDesc().stream()
                .map(DtoMapper::toEnrollmentResponse)
                .toList();
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new NotFoundException("Course not found"));
        courseRepository.delete(course);
        log.info("Deleted course {}", course.getCode());
    }

    @Transactional
    public void enrollStudent(EnrollmentRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Student not found"));
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Course not found"));
        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new ConflictException("Student is already enrolled in this course");
        }
        enrollmentRepository.save(Enrollment.builder()
                .student(student)
                .course(course)
                .enrolledAt(LocalDateTime.now())
                .build());
        log.info("Enrolled student {} into course {}", student.getStudentCode(), course.getCode());
    }

    @Transactional
    public void removeEnrollment(Long studentId, Long courseId) {
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new NotFoundException("Enrollment not found"));
        enrollmentRepository.delete(enrollment);
        log.info("Removed enrollment studentId={} courseId={}", studentId, courseId);
    }
}
