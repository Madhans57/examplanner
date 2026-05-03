package com.examplanner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.examplanner.dto.CreateExamScheduleRequest;
import com.examplanner.entity.Course;
import com.examplanner.entity.Enrollment;
import com.examplanner.entity.ExamHall;
import com.examplanner.entity.ExamSession;
import com.examplanner.entity.Role;
import com.examplanner.entity.Student;
import com.examplanner.entity.User;
import com.examplanner.exception.ConflictException;
import com.examplanner.repository.CourseRepository;
import com.examplanner.repository.EnrollmentRepository;
import com.examplanner.repository.ExamHallRepository;
import com.examplanner.repository.SeatingPlanRepository;
import com.examplanner.repository.StudentRepository;
import com.examplanner.repository.UserRepository;
import com.examplanner.service.ScheduleService;
import com.examplanner.service.SeatingService;
import java.util.Comparator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ScheduleServiceIntegrationTest {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private SeatingService seatingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private ExamHallRepository examHallRepository;

    @Autowired
    private SeatingPlanRepository seatingPlanRepository;

    private Course algorithms;
    private Course databases;
    private Student studentOne;
    private Student studentTwo;

    @BeforeEach
    void setUp() {
        algorithms = courseRepository.save(Course.builder().code("CSE101").title("Algorithms").credits(4).active(true).build());
        databases = courseRepository.save(Course.builder().code("CSE102").title("Databases").credits(4).active(true).build());

        studentOne = createStudent("student1", "s1@example.com", "STD-001");
        studentTwo = createStudent("student2", "s2@example.com", "STD-002");

        enroll(studentOne, algorithms);
        enroll(studentTwo, algorithms);
        enroll(studentOne, databases);

        examHallRepository.save(ExamHall.builder().code("H1").name("Main Hall").capacity(5).rowsCount(3).columnsCount(3).active(true).build());
        examHallRepository.save(ExamHall.builder().code("H2").name("Small Hall").capacity(2).rowsCount(2).columnsCount(2).active(true).build());
    }

    @Test
    void shouldChooseMinimumSufficientHallAndGenerateUniqueSeats() {
        var schedule = scheduleService.createSchedule(new CreateExamScheduleRequest(
                algorithms.getId(),
                LocalDate.now().plusDays(1),
                ExamSession.MORNING,
                LocalTime.of(9, 0),
                LocalTime.of(12, 0)
        ));

        assertThat(schedule.hall().code()).isEqualTo("H2");
        var seating = seatingService.generateSeating(schedule.id());
        assertThat(seating).hasSize(2);
        assertThat(seating.stream().map(s -> s.seatNumber()).distinct().count()).isEqualTo(2);
        assertThat(seating.stream().map(s -> s.studentId()).distinct().count()).isEqualTo(2);
    }

    @Test
    void shouldPreventStudentExamConflictAtSameDateAndSession() {
        scheduleService.createSchedule(new CreateExamScheduleRequest(
                algorithms.getId(),
                LocalDate.now().plusDays(2),
                ExamSession.AFTERNOON,
                LocalTime.of(13, 0),
                LocalTime.of(16, 0)
        ));

        assertThatThrownBy(() -> scheduleService.createSchedule(new CreateExamScheduleRequest(
                databases.getId(),
                LocalDate.now().plusDays(2),
                ExamSession.AFTERNOON,
                LocalTime.of(13, 0),
                LocalTime.of(16, 0)
        ))).isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldInterleaveStudentsFromTwoCoursesInSameHallAndSession() {
        examHallRepository.findAll().stream()
                .filter(hall -> hall.getCode().equals("H2"))
                .findFirst()
                .ifPresent(hall -> {
                    hall.setActive(false);
                    examHallRepository.save(hall);
                });

        Course circuits = courseRepository.save(Course.builder().code("ECE101").title("Circuits").credits(4).active(true).build());
        Student eceStudentOne = createStudent("ece1", "ece1@example.com", "ECE-001");
        Student eceStudentTwo = createStudent("ece2", "ece2@example.com", "ECE-002");
        enroll(eceStudentOne, circuits);
        enroll(eceStudentTwo, circuits);

        LocalDate examDate = LocalDate.now().plusDays(3);
        var cseSchedule = scheduleService.createSchedule(new CreateExamScheduleRequest(
                algorithms.getId(),
                examDate,
                ExamSession.MORNING,
                LocalTime.of(9, 0),
                LocalTime.of(12, 0)
        ));
        var eceSchedule = scheduleService.createSchedule(new CreateExamScheduleRequest(
                circuits.getId(),
                examDate,
                ExamSession.MORNING,
                LocalTime.of(9, 0),
                LocalTime.of(12, 0)
        ));

        assertThat(cseSchedule.hall().id()).isEqualTo(eceSchedule.hall().id());

        seatingService.generateSeating(cseSchedule.id());

        var courseOrder = seatingPlanRepository.findAll().stream()
                .filter(plan -> plan.getSchedule().getId().equals(cseSchedule.id())
                        || plan.getSchedule().getId().equals(eceSchedule.id()))
                .sorted(Comparator.comparingInt(plan -> plan.getSeatRow() * 100 + plan.getSeatColumn()))
                .map(plan -> plan.getSchedule().getCourse().getCode())
                .toList();

        assertThat(courseOrder).containsExactly("CSE101", "ECE101", "CSE101", "ECE101");
    }

    private Student createStudent(String username, String email, String code) {
        User user = userRepository.save(User.builder()
                .username(username)
                .password("encoded")
                .fullName(username)
                .email(email)
                .role(Role.ROLE_STUDENT)
                .enabled(true)
                .build());
        return studentRepository.save(Student.builder()
                .user(user)
                .studentCode(code)
                .department("CSE")
                .build());
    }

    private void enroll(Student student, Course course) {
        enrollmentRepository.save(Enrollment.builder()
                .student(student)
                .course(course)
                .enrolledAt(LocalDateTime.now())
                .build());
    }
}
