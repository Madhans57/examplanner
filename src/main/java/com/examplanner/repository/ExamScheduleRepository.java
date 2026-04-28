package com.examplanner.repository;

import com.examplanner.entity.ExamSchedule;
import com.examplanner.entity.ExamSession;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExamScheduleRepository extends JpaRepository<ExamSchedule, Long> {

    boolean existsByHallIdAndExamDateAndSession(Long hallId, LocalDate examDate, ExamSession session);

    List<ExamSchedule> findByHallIdAndExamDateAndSession(Long hallId, LocalDate examDate, ExamSession session);

    @Query("SELECT COALESCE(SUM(es.expectedStudents), 0) FROM ExamSchedule es WHERE es.hall.id = :hallId AND es.examDate = :examDate AND es.session = :session")
    long sumExpectedStudentsByHallAndDateAndSession(
            @Param("hallId") Long hallId,
            @Param("examDate") LocalDate examDate,
            @Param("session") ExamSession session
    );

    List<ExamSchedule> findByExamDateBetween(LocalDate startDate, LocalDate endDate);

    List<ExamSchedule> findByCourseId(Long courseId);

    Optional<ExamSchedule> findByIdAndCourseId(Long id, Long courseId);

    @Query("""
            select distinct es
            from ExamSchedule es
            join Enrollment e on e.course.id = es.course.id
            where e.student.id = :studentId
            order by es.examDate, es.startTime
            """)
    List<ExamSchedule> findSchedulesForStudent(@Param("studentId") Long studentId);

    @Query("""
            select count(es) > 0
            from ExamSchedule es
            join Enrollment e on e.course.id = es.course.id
            where e.student.id = :studentId
              and es.examDate = :examDate
              and es.session = :session
            """)
    boolean existsStudentConflict(
            @Param("studentId") Long studentId,
            @Param("examDate") LocalDate examDate,
            @Param("session") ExamSession session
    );

    @Query("""
            select distinct es
            from ExamSchedule es
            join InvigilatorAssignment ia on ia.schedule.id = es.id
            where ia.invigilator.id = :invigilatorId
            order by es.examDate, es.startTime
            """)
    List<ExamSchedule> findSchedulesForInvigilator(@Param("invigilatorId") Long invigilatorId);
}
