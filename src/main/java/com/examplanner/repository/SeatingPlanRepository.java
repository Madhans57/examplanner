package com.examplanner.repository;

import com.examplanner.entity.SeatingPlan;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatingPlanRepository extends JpaRepository<SeatingPlan, Long> {

    List<SeatingPlan> findByScheduleIdOrderBySeatRowAscSeatColumnAsc(Long scheduleId);

    Optional<SeatingPlan> findByScheduleIdAndStudentId(Long scheduleId, Long studentId);

    boolean existsByScheduleIdAndStudentId(Long scheduleId, Long studentId);

    void deleteByScheduleId(Long scheduleId);
}
