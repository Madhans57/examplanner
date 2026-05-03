package com.examplanner.repository;

import com.examplanner.entity.InvigilatorAssignment;
import com.examplanner.entity.ExamSession;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvigilatorAssignmentRepository extends JpaRepository<InvigilatorAssignment, Long> {

    boolean existsByScheduleIdAndInvigilatorId(Long scheduleId, Long invigilatorId);

    @Query("""
            select ia
            from InvigilatorAssignment ia
            join fetch ia.schedule s
            join fetch s.course
            join fetch s.hall
            where ia.invigilator.id = :invigilatorId
            order by s.examDate, s.startTime, ia.id
            """)
    List<InvigilatorAssignment> findDetailedByInvigilatorId(@Param("invigilatorId") Long invigilatorId);

    Optional<InvigilatorAssignment> findByIdAndInvigilatorId(Long id, Long invigilatorId);

    @Query("""
            select count(ia) > 0
            from InvigilatorAssignment ia
            where ia.invigilator.id = :invigilatorId
              and ia.schedule.examDate = :examDate
              and ia.schedule.session = :session
              and ia.schedule.hall.id <> :hallId
            """)
    boolean existsDutyConflictOutsideHall(
            @Param("invigilatorId") Long invigilatorId,
            @Param("examDate") LocalDate examDate,
            @Param("session") ExamSession session,
            @Param("hallId") Long hallId
    );
}
