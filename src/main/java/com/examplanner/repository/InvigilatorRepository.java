package com.examplanner.repository;

import com.examplanner.entity.Invigilator;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvigilatorRepository extends JpaRepository<Invigilator, Long> {

    Optional<Invigilator> findByUserUsername(String username);

    boolean existsByEmployeeCode(String employeeCode);
}
