package com.examplanner.repository;

import com.examplanner.entity.ExamHall;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamHallRepository extends JpaRepository<ExamHall, Long> {

    boolean existsByCode(String code);

    List<ExamHall> findByActiveTrueAndCapacityGreaterThanEqualOrderByCapacityAsc(Long capacity);
}
