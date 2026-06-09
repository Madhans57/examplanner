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

    List<ExamSchedule> findByHallIdAndExamDateAndSessionOrderByIdAsc(Long hallId, LocalDate examDate, ExamSession session);

    @Query("SELECT COALESCE(SUM(es.expectedStudents), 0) FROM ExamSchedule es WHERE es.hall.id = :hallId AND es.examDate = :examDate AND es.session = :session")
    long sumExpectedStudentsByHallAndDateAndSession(
            @Param("hallId") Long hallId,
            @Param("examDate") LocalDate examDate,
            @Param("session") ExamSession session
    );

    @Query("""
            select es
            from ExamSchedule es
            join fetch es.course
            join fetch es.hall
            where es.examDate between :startDate and :endDate
            order by es.examDate, es.startTime, es.id
            """)
    List<ExamSchedule> findDetailedByExamDateBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    List<ExamSchedule> findByCourseId(Long courseId);

    Optional<ExamSchedule> findByIdAndCourseId(Long id, Long courseId);

    @Query("""
            select distinct es
            from ExamSchedule es
            join fetch es.course
            join fetch es.hall
            join Enrollment e on e.course.id = es.course.id
            where e.student.id = :studentId
            order by es.examDate, es.startTime
            """)
    List<ExamSchedule> findDetailedSchedulesForStudent(@Param("studentId") Long studentId);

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

    /**
     * Fetches all schedules with their associated course and hall in a single query.
     * Prevents the N+1 query problem that occurs when iterating over schedules.
     */
    @Query("""
            select es
            from ExamSchedule es
            join fetch es.course
            join fetch es.hall
            order by es.examDate desc, es.startTime
            """)
    List<ExamSchedule> findAllWithDetails();
}
